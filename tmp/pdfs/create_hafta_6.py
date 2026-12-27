from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak, KeepTogether, Image
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.units import mm
from xml.sax.saxutils import escape

OUT = r'C:\Users\BurakYagizTurkmen\Desktop\Nakbul-main\output\pdf\Nakbul_Hafta_6_Kapanis_Raporu.pdf'
pdfmetrics.registerFont(TTFont('ArialTR', r'C:\Windows\Fonts\arial.ttf'))
pdfmetrics.registerFont(TTFont('ArialTRBold', r'C:\Windows\Fonts\arialbd.ttf'))
pdfmetrics.registerFontFamily('ArialTR', normal='ArialTR', bold='ArialTRBold')

navy = colors.HexColor('#16324F')
orange = colors.HexColor('#E87722')
gray = colors.HexColor('#526273')
styles = getSampleStyleSheet()
styles.add(ParagraphStyle(name='TitleTR', fontName='ArialTRBold', fontSize=15, leading=18, textColor=navy, spaceAfter=5))
styles.add(ParagraphStyle(name='SubTR', fontName='ArialTRBold', fontSize=9.5, leading=12, textColor=orange, spaceBefore=8, spaceAfter=3))
styles.add(ParagraphStyle(name='BodyTR', fontName='ArialTR', fontSize=8.45, leading=11.3, spaceAfter=3))
styles.add(ParagraphStyle(name='SmallTR', fontName='ArialTR', fontSize=7.7, leading=10.2, spaceAfter=2))
styles.add(ParagraphStyle(name='FootTR', fontName='ArialTR', fontSize=7, leading=8.5, textColor=gray, alignment=TA_CENTER))

def p(s, style='BodyTR'):
    return Paragraph(s, styles[style])

def section(title):
    return p(escape(title), 'SubTR')

def footer(canvas, doc):
    canvas.saveState()
    canvas.setStrokeColor(colors.HexColor('#DAE3EA'))
    canvas.line(16*mm, 15*mm, 194*mm, 15*mm)
    canvas.setFont('ArialTR', 7)
    canvas.setFillColor(gray)
    canvas.drawString(16*mm, 11*mm, 'Nakbul | 6. Hafta Kapanış Raporu')
    canvas.drawRightString(194*mm, 11*mm, str(doc.page))
    canvas.restoreState()

doc = SimpleDocTemplate(OUT, pagesize=A4, rightMargin=16*mm, leftMargin=16*mm,
                        topMargin=15*mm, bottomMargin=19*mm, title='Nakbul - 6. Hafta Kapanış Raporu')
story = [p('NAKBUL | 6. HAFTA KAPANIŞ RAPORU', 'TitleTR'),
         p('<b>Öğrenci:</b> Burak Yağız Türkmen &nbsp; <b>No:</b> 231903041 &nbsp; <b>Tarih:</b> [Teslim tarihi]', 'SmallTR'),
         p('<b>Proje:</b> Yük sahibi, sürücü ve nakliye firmasını buluşturan Android uygulaması', 'SmallTR'),
         p('<b>Git:</b> https://github.com/bytburaks/Nakbul', 'SmallTR'),
         p('<b>Atanmış kişisel kısıt (öğrencinin aktardığı eğitmen geri bildirimi):</b> Konum tabanlı yük eşleştirme ve yakın uygun yükleri öne çıkarma. Fiyat tahmini ile FCM bildirimi ayrı geliştirme önerileridir. Özgün eğitmen mesajı henüz kanıt dosyalarına eklenmedi.', 'SmallTR')]

story += [section('1. Bu haftaki hedef ve durum'),
          p('Hedef, son sürümü ve teslim kanıtlarını final sunumu için toplamaktı. Kodda rol bazlı ekranlar, ilan ve teklif akışları, Firebase veri yönetimi, harita/rota ve kabul edilen taşımada konum takibi bulunuyor. Projede AAB dosyası ve mimari sunum mevcut. Play Console kapalı test Alpha 8 (1.6) kanıtlandı; yerel AAB eşleşmesi, gerçek cihaz test ayrıntısı ve kod donması ayrıca doğrulanmalı.')]

story += [section('2. Final paketi kontrol listesi')]
items = [
    ('VAR', 'GitHub web geçmişinde 24 Aralık 2026’ya kadar commitler var; yerel iç Git kopyası 25 Kasım’da kalmış. Dört kod farkı commitlerle belgelendi.'),
    ('VAR', 'Güncel README atanmış konum tabanlı kısıtı ve diğer özellikleri açıklıyor; iç Git deposuna aktarılıp commit edilmeli.'),
    ('VAR', 'Mimari diyagram/sunum: output/pdf/Nakbul_Veri_Kullanimi_ve_Mimari_Sunum.pdf'),
    ('VAR', 'H6 özgün raporu s.2 altı aşamalı AI günlüğü içeriyor; bu oturumdaki üç kod düzeltmesinin öncesi/sonrası ayrı dosyada.'),
    ('EKSİK', 'İmzalı release APK bulunamadı.'),
    ('VAR', 'AAB dosyası: app/release/app-release.aab; son Play Console sürümüyle eşleşmesi doğrulanmalı.'),
    ('VAR', 'H3 dahili test, H6 Play Console kapalı test Alpha 8 (1.6) ve Google Play mağaza sayfası (10+ indirme) görselleri reports/kanitlar içinde.'),
    ('EKSİK', 'Pazarlama paketinin teslim içeriği ayrıca doğrulanmalı.'),
    ('VAR', 'H1-H4 birleşik rapor, H5 test belgesi ve H6 özgün raporu reports/kanitlar klasöründe.'),
]
for symbol, item in items:
    story.append(p(f'<font color="#E87722"><b>{symbol}</b></font> &nbsp; {escape(item)}', 'SmallTR'))

story += [section('3. Altı haftanın özeti: üç temel karar'),
          p('Nakbul, sürücülerin özellikle parsiyel yük bulması ve ödeme koşullarını önceden görebilmesi sorunundan yola çıktı. Yük sahibi ilan açıyor; sürücü veya firma yükü inceleyip teklif veriyor; ilan sahibi teklifi değerlendiriyor. Kabul edilen taşıma için konum takibi, bildirimler, rota ve fiyat tahmini akışları geliştirildi. Haftalık ilerleme tarihleri önceki raporlarla doğrulanmalı.'),
          p('<b>1. Üç rol:</b> Yük sahibi, sürücü ve nakliye firmasına ayrı iş akışları sunmak için seçildi.'),
          p('<b>2. Firebase:</b> Authentication ve Firestore, hesap, ilan, teklif, bildirim ve taşıma kayıtlarını ortak altyapıda yönetmek için seçildi.'),
          p('<b>3. Atanmış kısıtın bütünleşmesi:</b> Konuma göre yakınlık sıralaması sürücünün yük bulma ekranına bağlandı. Teklif verme ve fiyat tahmini ek özelliklerdir; FCM bildirimi uygulanmadı.'),
          PageBreak()]

story += [p('NAKBUL | KANIT VE DEĞERLENDİRME', 'TitleTR'),
          section('4. AI kullanım özeti'),
          p('<b>H6 özgün AI günlüğü:</b> Altı aşama (Hafta6_Orijinal.pdf s.2): ilan özellikleri, açılış hatası, gizlilik politikası, hesap silme sayfası, mağaza sayfası ve final belgeleri. Görev, çıktı, öğrenci müdahalesi ve gerekçe sütunları vardır. Altı haftalık toplam ayrıca sayılmalı.')]
rows = [[p('<b>AI’nın yanlış/zayıf çıktısı</b>', 'SmallTR'), p('<b>Neden sorun?</b>', 'SmallTR'), p('<b>Yapılan düzeltme / kanıt</b>', 'SmallTR')]]
rows += [
    [p('1. Gradle Properties ifadesi çözümlenmedi.', 'SmallTR'), p('Yapılandırma derlenmedi.', 'SmallTR'), p('Import/load düzeltildi; derleme geçti.', 'SmallTR')],
    [p('2. Hesap silme, bitmiş taşımayı Aktif yapıyordu.', 'SmallTR'), p('Konum erişimi yeniden açılabilirdi.', 'SmallTR'), p('Terminal durum korundu; emülatör testi geçti.', 'SmallTR')],
    [p('3. Kabul edilen teklif silinemiyordu.', 'SmallTR'), p('Hesap silme izin hatası verebilirdi.', 'SmallTR'), p('Atama sonrası dar silme izni eklendi; test geçti.', 'SmallTR')],
]
table = Table(rows, colWidths=[62*mm, 49*mm, 67*mm], repeatRows=1)
table.setStyle(TableStyle([('BACKGROUND',(0,0),(-1,0),colors.HexColor('#EAF0F5')),
                           ('GRID',(0,0),(-1,-1),0.4,colors.HexColor('#C8D4DE')),
                           ('VALIGN',(0,0),(-1,-1),'TOP'),('LEFTPADDING',(0,0),(-1,-1),5),
                           ('RIGHTPADDING',(0,0),(-1,-1),5),('TOPPADDING',(0,0),(-1,-1),5),
                           ('BOTTOMPADDING',(0,0),(-1,-1),5)]))
story += [table, Spacer(1,3*mm), p('Bu oturumun kod düzeltmeleri: reports/AI_Kod_Duzeltme_Kanitlari.md. H3/H4 ile ilişkili dört gerçek GitHub kod farkı: reports/GitHub_Commit_Oncesi_Sonrasi.md. Commitler AI katkısını tek başına kanıtlamaz.', 'SmallTR')]

story += [section('5. Son sürüm ve final savunması'),
          p('<b>Google Play kanıtı:</b> Play Console ekranı etkin Kapalı test - Alpha kanalında son sürümün 8 (1.6) olduğunu ve 24 Aralık 16:25’te belirli test kullanıcılarına sunulduğunu gösteriyor. Mağaza ekranı NakBul için Install düğmesi ve 10+ indirme gösteriyor. Geliştirici Harun Orhan; H3 raporuna göre arkadaşın hesabı kullanılmış. Mağaza ekranında sürüm/kanal yok; üretim yayını kanıtlanmadı. Yerel yapılandırma 7/1.5; AAB ile Console sürümü eşleştirilmeli.'),
          p('<b>Canlı demo:</b> [Gerçek cihaz, tarih ve test sonucu].'),
          p('<b>Change Request:</b> Final oturumu henüz yapılmadı. Verilecek istek, yapılan değişiklik ve test sonucu oturumdan sonra sonuç notuna yazılacak.')]

story += [section('6. Yeniden yapsaydım neyi farklı yapardım?'),
          p('Haftalık raporları, AI günlüğünü ve test kanıtlarını geliştirme sırasında tek klasörde düzenli tutardım. README’yi her önemli özellikten sonra güncellerdim. İmzalı APK ve AAB’yi erken üretip gerçek cihazda tekrar tekrar denerdim. Mağaza sayfası ile Play Console ekran görüntülerini her sürüm yüklemesinde arşivlerdim.')]

story += [section('7. Teslim öncesi eksikler'),
          p('Bu oturuma ait üç AI kod düzeltmesi ve H3/H4 ile ilişkili dört GitHub kod farkı eklendi. Kod commitleri AI kullanımını tek başına kanıtlamaz. Son yerel değişikliklerin commitleri ve release APK eksik. H5 cihaz/tarih bilgisi eksik. Atanmış konum kısıtı eğitmen geri bildiriminden öğrenci tarafından aktarıldı; özgün mesaj dosyası eklenmeli. FCM push yoktur.'),
          section('8. Güvenlik incelemesi'),
          p('Tam Firestore kuralları yerel firestore.rules dosyasında düzeltildi. Üç kullanıcı kimliğiyle 36 emülatör izin/ret testi geçti; debug Java derlemesi başarılı. ownerId değişimi engellendi, biten taşımada konum okuması kapatıldı, teklif alanları daraltıldı ve pickup_passed bildirimi eklendi. Stadia anahtarı kaynak koddan yerel yapılandırmaya taşındı; sağlayıcıda yenilenmesi/kısıtlanması gerekiyor. Firebase Console yayını ve gerçek cihaz testi henüz doğrulanmadı.'),
          Spacer(1,5*mm),
          p('<b>Dayanak:</b> Proje kaynak kodu ve dosyaları; Final Projesi Öğrenci Kılavuzu (6. hafta); Nakbul veri kullanımı ve mimari sunumu.', 'SmallTR')]

doc.build(story, onFirstPage=footer, onLaterPages=footer)
print(OUT)
