from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, Image, PageBreak, Preformatted
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.units import mm
from reportlab.lib.pagesizes import A4
from pathlib import Path

ROOT = Path(r'C:\Users\BurakYagizTurkmen\Desktop\Nakbul-main')
OUT = ROOT / 'output/pdf/Nakbul_H3_H6_Kanit_Eki.pdf'
pdfmetrics.registerFont(TTFont('ArialTR', r'C:\Windows\Fonts\arial.ttf'))
pdfmetrics.registerFont(TTFont('ArialTRBold', r'C:\Windows\Fonts\arialbd.ttf'))
pdfmetrics.registerFontFamily('ArialTR', normal='ArialTR', bold='ArialTRBold')

navy = colors.HexColor('#123252')
orange = colors.HexColor('#E87722')
gray = colors.HexColor('#526273')
styles = getSampleStyleSheet()
styles.add(ParagraphStyle(name='TitleTR', fontName='ArialTRBold', fontSize=15, leading=18, textColor=navy, spaceAfter=6))
styles.add(ParagraphStyle(name='HeadTR', fontName='ArialTRBold', fontSize=10, leading=13, textColor=orange, spaceBefore=8, spaceAfter=4))
styles.add(ParagraphStyle(name='BodyTR', fontName='ArialTR', fontSize=8.4, leading=11.5, spaceAfter=4))
styles.add(ParagraphStyle(name='SmallTR', fontName='ArialTR', fontSize=7.2, leading=9.8, spaceAfter=2))
styles.add(ParagraphStyle(name='CodeTR', fontName='Courier', fontSize=7.2, leading=9.8, spaceAfter=3))

def p(text, sty='BodyTR'):
    return Paragraph(text, styles[sty])

def footer(c, doc):
    c.saveState()
    c.setStrokeColor(colors.HexColor('#DAE3EA'))
    c.line(16*mm, 15*mm, 194*mm, 15*mm)
    c.setFont('ArialTR', 7)
    c.setFillColor(gray)
    c.drawString(16*mm, 11*mm, 'Nakbul | H3-H6 Kanıt Eki')
    c.drawRightString(194*mm, 11*mm, str(doc.page))
    c.restoreState()

doc = SimpleDocTemplate(str(OUT), pagesize=A4, leftMargin=16*mm, rightMargin=16*mm,
                        topMargin=15*mm, bottomMargin=19*mm, title='Nakbul H3-H6 Kanıt Eki')
story = [p('NAKBUL | H3-H6 KANIT EKİ', 'TitleTR'),
         p('<b>Öğrenci:</b> Burak Yağız Türkmen &nbsp;&nbsp; <b>No:</b> 231903041 &nbsp;&nbsp; <b>Git:</b> github.com/bytburaks/Nakbul', 'SmallTR'),
         p('<b>Atanmış kişisel kısıt (öğrencinin aktardığı eğitmen geri bildirimi):</b> Konum tabanlı yük eşleştirme; yakın uygun yükleri öne çıkarma. Fiyat tahmini ve FCM bildirimi ayrı önerilerdir. Özgün eğitmen mesajı dosyası henüz eklenmedi. Mevcut kodda cihazda yakınlık sıralaması var; GeoFire coğrafi sorgu ve FCM sunucu push yoktur.', 'BodyTR'),
         p('1. Uygulama ekranlarından kanıtlar', 'HeadTR')]

images = [
    ('Teklif formu', 'Teklif_Formu.jpg'),
    ('Yakın yük: 46,7 km', 'Konuma_Gore_Yuk_Ornek2.jpg'),
    ('Uzak yük: 1251,9 km', 'Konuma_Gore_Yuk_Ornek1.jpg'),
    ('Cihaz bildirimi', 'Bildirim_Teklif_Red.png'),
]
cells = []
for label, filename in images:
    path = ROOT / 'reports/kanitlar' / filename
    cells.append([p(label, 'SmallTR'), Image(str(path), width=40*mm, height=89*mm)])
table = Table([cells], colWidths=[44*mm]*4)
table.setStyle(TableStyle([('VALIGN',(0,0),(-1,-1),'TOP'),('LEFTPADDING',(0,0),(-1,-1),2),
                           ('RIGHTPADDING',(0,0),(-1,-1),2),('TOPPADDING',(0,0),(-1,-1),2)]))
story += [table,
          Spacer(1,3*mm),
          p('Kaynak görseller reports/kanitlar klasöründe ayrı dosyalar hâlinde korunur. Yakın/uzak ekranları sürücünün konumuna göre uzaklık ve yön bilgisini gösterir; sıralamanın kod karşılığı DriverDashboardActivity.applyDistanceAndSort() içindedir.', 'SmallTR'),
          p('2. Eski haftalık raporlarda bulunan kanıtlar', 'HeadTR'),
          p('<b>H3:</b> Hafta3_Orijinal.pdf, s.1 “Daha Belli Değil” yazar. Hafta3_Ic_Test.png, 1.0 sürümünü dahili testte gösterir. <b>H4:</b> Hafta4_Orijinal.pdf, s.1 teklif ekranını, s.2 eski/yeni aktif ilan sayacını, s.3 adres arama sorununu gösterir. <b>H5:</b> Hafta5_Orijinal.pdf, s.1-4 sekiz test senaryosu ve ekran görüntüleri içerir. <b>H6:</b> Hafta6_Orijinal.pdf, s.3 test kullanıcılarına sunulan 8 (1.6) sürümünü gösterir.', 'SmallTR'),
          PageBreak(),
          p('KOD VE DOĞRULAMA EŞLEMESİ', 'TitleTR'),
          p('3. H3 için doğrulanabilir önce/sonra kodu', 'HeadTR'),
          p('H3 raporu, Play Console için varsayılan paket adının değiştirildiğini anlatır. GitHub commit c660798 (6 Aralık 2026) şu gerçek farkı gösterir:', 'BodyTR'),
          Preformatted('ÖNCE  (c660798 diff / app/build.gradle.kts)\nnamespace     = "com.example.nakbul"\napplicationId = "com.example.nakbul"\n\nSONRA  (c660798 diff / app/build.gradle.kts)\nnamespace     = "com.bytburak.nakbul"\napplicationId = "com.bytburak.nakbul"', styles['CodeTR']),
          p('Commit: github.com/bytburaks/Nakbul/commit/c660798f7107f66726ca957febb4a95d39b527fd. H3 AI günlüğü paket adı sorununu anlatır. H3 PDF tarihsizdir; 6 Aralık commitiyle tarih çelişkisi iddia edilemez. Commit AI konuşmasını tek başına kanıtlamaz.', 'SmallTR'),
          p('4. H4 sorunları için mevcut kod ve eski görsel', 'HeadTR'),
          p('<b>Aktif ilan sayacı:</b> H4 s.2 eski ekranda “1000+”, yeni ekranda “5” gösterir. Commit c660798, XML’de <font name="Courier">android:text="1000+"</font> satırını <font name="Courier">"0"</font> yapar ve DriverDashboardActivity’ye liste boyutuyla sayaç güncellemesi ekler.', 'BodyTR'),
          p('<b>Konuma göre sıralama:</b> DriverDashboardActivity.applyDistanceAndSort(), sürücü konumuyla ilanın başlangıç noktasının uzaklığını hesaplar ve listeyi bu değere göre sıralar. Adres koordinatı olmayan ilanlar sona alınır.', 'BodyTR'),
          p('<b>Photon yedeği:</b> H4 s.3 adres arama sorununu gösterir. Commit 69ba1b6, CreateLoadActivity’ye Photon boşsa Nominatim sorgulayan akışı ekler. Commit 90e6a64, yük detayına geri düğmesi davranışı ekler. Kod parçaları ve bağlantılar: reports/GitHub_Commit_Oncesi_Sonrasi.md.', 'BodyTR'),
          p('5. Test ve yayın kanıtlarının sınırı', 'HeadTR'),
          p('H5 ekran görüntüleri, giriş, teklif kabulü ve hesap silme gibi akışların cihazda denendiğini gösterir. Belgede cihaz modeli/tarih ve başarısız 6. senaryonun düzeltme kanıtı yoktur. Yeni Play Console görseli etkin kapalı test Alpha kanalında 8 (1.6) sürümünü; Google Play mağaza görüntüsü ise Install seçeneğini ve 10+ indirmeyi gösterir. Mağaza görseli sürüm/kanal göstermez. Firestore emülatörünün 36/36 senaryosu ve Android debug Java derlemesi geçti.', 'BodyTR'),
          Image(str(ROOT / 'reports/kanitlar/Google_Play_Magaza_Sayfasi.png'), width=125*mm, height=79*mm),
          p('Google Play kullanıcı sayfası görüntüsü: Install, dört uygulama ekranı, 10+ indirme. Kaynak dosya reports/kanitlar/Google_Play_Magaza_Sayfasi.png.', 'SmallTR'),
          p('6. Eksik kalan doğrulamalar', 'HeadTR'),
          p('Eğitmen geri bildiriminin özgün ekran görüntüsü/dosyası; konuma göre eşleştirmenin sistematik testi; FCM önerisi uygulanacaksa sunucu push testi; GitHub farklarının AI konuşmalarıyla eşlemesi; son yerel değişikliklerin commitleri; H5 cihaz/tarih bilgisi; üretim yayını kanıtı.', 'BodyTR'),
          p('Ayrıntılı kaynak ve sınır listesi: reports/Puan_Kaybi_Kanit_Matrisi.md. Bu ek, geçmiş raporları geriye dönük yeniden yazmaz.', 'SmallTR'),
          PageBreak(),
          p('PLAY CONSOLE | KAPALI TEST KANITI', 'TitleTR'),
          p('Play Console görüntüsünde “Kapalı test - Alpha” kanalı etkin, son sürüm 8 (1.6) ve 2 ülke/bölge görünüyor. Sürüm 24 Aralık 16:25’te belirli test kullanıcılarına sunulmuş. Bu görüntü üretim kanalı yayını kanıtı değildir.', 'BodyTR'),
          Image(str(ROOT / 'reports/kanitlar/Play_Console_Kapali_Test_Alpha_8_1_6.png'), width=178*mm, height=92*mm),
          p('Kaynak: reports/kanitlar/Play_Console_Kapali_Test_Alpha_8_1_6.png', 'SmallTR'),
          p('Yerel app/build.gradle.kts dosyasında sürüm 7/1.5 yazıyor. Bu nedenle yerel AAB’nin Play Console’daki 8/1.6 ile aynı paket olduğunu ayrıca doğrulamak gerekir.', 'BodyTR'),
          PageBreak(),
          p('GITHUB COMMITLERİ | KOD FARKLARI', 'TitleTR'),
          p('Aşağıdaki parçalar GitHub commit ekranlarındaki gerçek değişikliklerden seçildi. Tam dosya ve bağlantılar: reports/GitHub_Commit_Oncesi_Sonrasi.md.', 'BodyTR'),
          p('1. Paket adı ve uygulama kimliği - c660798 (6 Aralık)', 'HeadTR'),
          Preformatted('- namespace = "com.example.nakbul"\n+ namespace = "com.bytburak.nakbul"\n- applicationId = "com.example.nakbul"\n+ applicationId = "com.bytburak.nakbul"', styles['CodeTR']),
          p('github.com/bytburaks/Nakbul/commit/c660798f7107f66726ca957febb4a95d39b527fd', 'SmallTR'),
          p('2. Sabit aktif ilan sayısı - c660798 (6 Aralık)', 'HeadTR'),
          Preformatted('- android:text="1000+"\n+ android:text="0"\n+ tvActiveLoads.setText(String.valueOf(freightList.size()));', styles['CodeTR']),
          p('XML sabit sayısı kaldırıldı; Java kodu liste boyutunu ekrana yazıyor.', 'SmallTR'),
          p('3. Photon boş sonuç yedeği - 69ba1b6 (8 Aralık)', 'HeadTR'),
          Preformatted('+ List<AddressSuggestion> results = getPhotonAddressSuggestions(query);\n+ if (results.isEmpty() && !Thread.currentThread().isInterrupted()) {\n+     results = getNominatimAddressSuggestions(query);\n+ }', styles['CodeTR']),
          p('github.com/bytburaks/Nakbul/commit/69ba1b69aa555e00f9052f30829a1080e5e3c650', 'SmallTR'),
          p('4. Yük detayından geri dönüş - 90e6a64 (21 Aralık)', 'HeadTR'),
          Preformatted('+ findViewById(R.id.btnDetailBack).setOnClickListener(view -> finish());', styles['CodeTR']),
          p('github.com/bytburaks/Nakbul/commit/90e6a64b11db301c398ea4ced95f0ceb5a30d497', 'SmallTR'),
          p('<b>Sınır:</b> Bu commitler kod değişimlerini ve tarihlerini kanıtlar; kodun AI tarafından üretildiğini tek başına kanıtlamaz. H3 günlüğü AI yardımını anlatır, fakat özgün PDF tarihsizdir; commit tarihiyle bir çelişki çıkarılamaz.', 'BodyTR')]

doc.build(story, onFirstPage=footer, onLaterPages=footer)
print(OUT)
