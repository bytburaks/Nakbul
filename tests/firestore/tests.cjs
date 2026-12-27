const fs = require('node:fs');
const path = require('node:path');
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require('@firebase/rules-unit-testing');
const {
  doc, getDoc, setDoc, updateDoc, deleteDoc, collection, getDocs,
  query, where, serverTimestamp, writeBatch,
} = require('firebase/firestore');

async function main() {
  const rules = fs.readFileSync(path.resolve(__dirname, '../../firestore.rules'), 'utf8');
  const env = await initializeTestEnvironment({
    projectId: 'demo-nakbul',
    firestore: { host: '127.0.0.1', port: 8085, rules },
  });
  let passed = 0;
  async function check(name, expected, action) {
    try {
      await (expected === 'allow' ? assertSucceeds(action()) : assertFails(action()));
      passed++;
      process.stdout.write(`PASS ${name}\n`);
    } catch (error) {
      process.stderr.write(`FAIL ${name}: ${error.message}\n`);
      throw error;
    }
  }
  try {
    await env.withSecurityRulesDisabled(async ctx => {
      const db = ctx.firestore();
      await setDoc(doc(db, 'users/owner'), { role: 'owner' });
      await setDoc(doc(db, 'users/driver'), { role: 'driver' });
      await setDoc(doc(db, 'users/other'), { role: 'driver' });
      await setDoc(doc(db, 'loads/load1'), {
        ownerId: 'owner', status: 'Taşıyıcı Bulundu',
        acceptedBidderId: 'driver', acceptedOfferId: 'load1_driver',
        title: 'Yük', createdAt: 1,
      });
      await setDoc(doc(db, 'offers/load1_driver'), {
        ownerId: 'owner', bidderId: 'driver', loadId: 'load1',
        amount: 500, description: 'Teklif', status: 'Kabul Edildi',
      });
      await setDoc(doc(db, 'active_transports/load1'), {
        loadId: 'load1', driverId: 'driver', latitude: 40, longitude: 29,
        accuracy: 5, speed: 0, trackingActive: true,
      });
      await setDoc(doc(db, 'active_transports/load1/location_history/p1'), {
        latitude: 40, longitude: 29, accuracy: 5, speed: 0,
      });
    });
    const anon = env.unauthenticatedContext().firestore();
    const owner = env.authenticatedContext('owner').firestore();
    const driver = env.authenticatedContext('driver').firestore();
    const other = env.authenticatedContext('other').firestore();

    await check('anonymous load read denied', 'deny', () => getDoc(doc(anon, 'loads/load1')));
    await check('owner load read allowed', 'allow', () => getDoc(doc(owner, 'loads/load1')));
    await check('other cannot change ownerId', 'deny', () => updateDoc(doc(other, 'loads/load1'), {ownerId:'other'}));
    await check('owner cannot change ownerId', 'deny', () => updateDoc(doc(owner, 'loads/load1'), {ownerId:'other'}));
    await check('other cannot read offer', 'deny', () => getDoc(doc(other, 'offers/load1_driver')));
    await check('driver cannot change offer ownerId', 'deny', () => updateDoc(doc(driver, 'offers/load1_driver'), {ownerId:'other'}));
    await check('other cannot read location', 'deny', () => getDoc(doc(other, 'active_transports/load1')));
    await check('owner can read active location', 'allow', () => getDoc(doc(owner, 'active_transports/load1')));
    await check('driver can read active location', 'allow', () => getDoc(doc(driver, 'active_transports/load1')));
    await check('other cannot read history', 'deny', () => getDoc(doc(other, 'active_transports/load1/location_history/p1')));
    await check('owner can read history', 'allow', () => getDoc(doc(owner, 'active_transports/load1/location_history/p1')));
    await check('other cannot change tracking', 'deny', () => updateDoc(doc(other, 'active_transports/load1'), {latitude:41}));
    await env.withSecurityRulesDisabled(async ctx => {
      await updateDoc(doc(ctx.firestore(), 'loads/load1'), {status:'Tamamlandı'});
    });
    await check('owner cannot read finished location', 'deny', () => getDoc(doc(owner, 'active_transports/load1')));
    await check('driver cannot read finished history', 'deny', () => getDoc(doc(driver, 'active_transports/load1/location_history/p1')));
    await check('driver can stop tracking after finish', 'allow', () => updateDoc(doc(driver, 'active_transports/load1'), {trackingActive:false, updatedAt:serverTimestamp()}));
    await check('owner cannot reopen finished load', 'deny', () => updateDoc(doc(owner, 'loads/load1'), {status:'Aktif'}));
    await check('driver cannot reopen finished load', 'deny', () => updateDoc(doc(driver, 'loads/load1'), {
      acceptedOfferId:require('firebase/firestore').deleteField(),
      acceptedBidderId:require('firebase/firestore').deleteField(),
      status:'Aktif', updatedAt:serverTimestamp(),
    }));
    await check('driver can clear finished assignment without reopening', 'allow', () => updateDoc(doc(driver, 'loads/load1'), {
      acceptedOfferId:require('firebase/firestore').deleteField(),
      acceptedBidderId:require('firebase/firestore').deleteField(),
      updatedAt:serverTimestamp(),
    }));

    await check('owner can create own load', 'allow', () => setDoc(doc(owner, 'loads/load2'), {
      ownerId:'owner', status:'Aktif', title:'Yeni yük', createdAt:2,
    }));
    await check('other cannot create load for owner', 'deny', () => setDoc(doc(other, 'loads/fake'), {
      ownerId:'owner', status:'Aktif', title:'Sahte', createdAt:2,
    }));
    await check('driver can make offer', 'allow', () => setDoc(doc(driver, 'offers/load2_driver'), {
      ownerId:'owner', bidderId:'driver', loadId:'load2', amount:600,
      description:'Teklif', status:'Bekliyor', loadTitle:'Yeni yük', route:'A-B',
      createdAt:serverTimestamp(), updatedAt:serverTimestamp(),
    }));
    await check('owner can query own offers', 'allow', () => getDocs(query(collection(owner, 'offers'), where('ownerId', '==', 'owner'))));
    await check('driver can query own offers', 'allow', () => getDocs(query(collection(driver, 'offers'), where('bidderId', '==', 'driver'))));
    await check('unfiltered offers query denied', 'deny', () => getDocs(collection(other, 'offers')));
    await check('driver can update own offer', 'allow', () => updateDoc(doc(driver, 'offers/load2_driver'), {
      amount:650, description:'Yeni teklif', updatedAt:serverTimestamp(),
    }));
    await check('other cannot change offer metadata', 'deny', () => updateDoc(doc(other, 'offers/load2_driver'), {
      description:'Sahte',
    }));
    await check('driver cannot change extra offer field', 'deny', () => updateDoc(doc(driver, 'offers/load2_driver'), {
      privileged:true,
    }));
    await check('owner can accept offer in batch', 'allow', () => {
      const batch = writeBatch(owner);
      batch.update(doc(owner, 'offers/load2_driver'), {status:'Kabul Edildi', updatedAt:serverTimestamp()});
      batch.update(doc(owner, 'loads/load2'), {
        status:'Taşıyıcı Bulundu', acceptedOfferId:'load2_driver',
        acceptedBidderId:'driver', updatedAt:serverTimestamp(),
      });
      return batch.commit();
    });
    await check('owner can create load with mixed offer history', 'allow', () => setDoc(doc(owner, 'loads/load3'), {
      ownerId:'owner', status:'Aktif', title:'Karışık teklifler', createdAt:3,
    }));
    await check('driver can offer on load3', 'allow', () => setDoc(doc(driver, 'offers/load3_driver'), {
      ownerId:'owner', bidderId:'driver', loadId:'load3', amount:700, status:'Bekliyor',
    }));
    await check('other can offer on load3', 'allow', () => setDoc(doc(other, 'offers/load3_other'), {
      ownerId:'owner', bidderId:'other', loadId:'load3', amount:800, status:'Bekliyor',
    }));
    await check('owner can reject one offer before accepting another', 'allow', () =>
      updateDoc(doc(owner, 'offers/load3_other'), {status:'Reddedildi', updatedAt:serverTimestamp()}));
    await check('batch that rewrites an already rejected offer is denied', 'deny', () => {
      const batch = writeBatch(owner);
      batch.update(doc(owner, 'offers/load3_driver'), {status:'Kabul Edildi', updatedAt:serverTimestamp()});
      batch.update(doc(owner, 'offers/load3_other'), {status:'Reddedildi', updatedAt:serverTimestamp()});
      batch.update(doc(owner, 'loads/load3'), {
        status:'Taşıyıcı Bulundu', acceptedOfferId:'load3_driver',
        acceptedBidderId:'driver', updatedAt:serverTimestamp(),
      });
      return batch.commit();
    });
    await check('batch skipping an already rejected offer is allowed', 'allow', () => {
      const batch = writeBatch(owner);
      batch.update(doc(owner, 'offers/load3_driver'), {status:'Kabul Edildi', updatedAt:serverTimestamp()});
      batch.update(doc(owner, 'loads/load3'), {
        status:'Taşıyıcı Bulundu', acceptedOfferId:'load3_driver',
        acceptedBidderId:'driver', updatedAt:serverTimestamp(),
      });
      return batch.commit();
    });
    await check('previously rejected offer remains rejected', 'allow', async () => {
      const snapshot = await getDoc(doc(owner, 'offers/load3_other'));
      if (snapshot.get('status') !== 'Reddedildi') throw new Error('status changed');
    });
    await check('owner cannot swap accepted driver', 'deny', () => updateDoc(doc(owner, 'loads/load2'), {acceptedBidderId:'other'}));
    await check('driver can create active location', 'allow', () => setDoc(doc(driver, 'active_transports/load2'), {
      loadId:'load2', driverId:'driver', latitude:40, longitude:29,
      accuracy:5, speed:0, position:null, trackingActive:true,
      updatedAt:serverTimestamp(),
    }));
    await check('driver can mark pickup passed', 'allow', () => updateDoc(doc(driver, 'active_transports/load2'), {
      pickupPassedAlerted:true,
    }));
    await check('driver can create pickup notification', 'allow', () => setDoc(doc(driver, 'notifications/pickup1'), {
      senderId:'driver', recipientId:'owner', offerId:null, loadId:'load2',
      type:'pickup_passed', title:'Yük alma noktası geçildi', body:'Bilgi',
      delivered:false, read:false, createdAt:serverTimestamp(),
    }));
    await check('owner can read pickup notification', 'allow', () => getDoc(doc(owner, 'notifications/pickup1')));
    await check('other cannot read pickup notification', 'deny', () => getDoc(doc(other, 'notifications/pickup1')));
    await check('driver can clear own assignment', 'allow', () => updateDoc(doc(driver, 'loads/load2'), {
      acceptedOfferId:require('firebase/firestore').deleteField(),
      acceptedBidderId:require('firebase/firestore').deleteField(),
      status:'Aktif', updatedAt:serverTimestamp(),
    }));
    await check('driver can delete cleared accepted offer', 'allow', () => deleteDoc(doc(driver, 'offers/load2_driver')));

    process.stdout.write(`RESULT ${passed} passed\n`);
  } finally {
    await env.cleanup();
  }
}
main().catch(error => { process.stderr.write(String(error.stack || error) + '\n'); process.exitCode = 1; });
