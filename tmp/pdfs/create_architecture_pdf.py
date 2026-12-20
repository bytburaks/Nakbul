from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak,
    KeepTogether, Flowable
)

OUT = r"C:\Users\BurakYagizTurkmen\Desktop\Nakbul-main\output\pdf\Nakbul_Veri_Kullanimi_ve_Mimari_Sunum.pdf"
pdfmetrics.registerFont(TTFont("Arial", r"C:\Windows\Fonts\arial.ttf"))
pdfmetrics.registerFont(TTFont("Arial-Bold", r"C:\Windows\Fonts\arialbd.ttf"))

NAVY = colors.HexColor("#123252")
ORANGE = colors.HexColor("#FF8500")
LIGHT = colors.HexColor("#F3F6FA")
MID = colors.HexColor("#DCE4EC")
TEXT = colors.HexColor("#17212B")
GREEN = colors.HexColor("#18864B")
RED = colors.HexColor("#B33535")

styles = getSampleStyleSheet()
styles.add(ParagraphStyle(name="BodyTR", fontName="Arial", fontSize=10.2, leading=14.2, textColor=TEXT, spaceAfter=5))
styles.add(ParagraphStyle(name="SmallTR", fontName="Arial", fontSize=8.5, leading=11.2, textColor=TEXT))
styles.add(ParagraphStyle(name="TitleTR", fontName="Arial-Bold", fontSize=28, leading=33, textColor=colors.white, alignment=TA_LEFT))
styles.add(ParagraphStyle(name="SubTitleTR", fontName="Arial", fontSize=13, leading=18, textColor=colors.HexColor("#DDE8F3")))
styles.add(ParagraphStyle(name="H1TR", fontName="Arial-Bold", fontSize=18, leading=22, textColor=NAVY, spaceBefore=2, spaceAfter=10))
styles.add(ParagraphStyle(name="H2TR", fontName="Arial-Bold", fontSize=13, leading=16, textColor=ORANGE, spaceBefore=8, spaceAfter=5))
styles.add(ParagraphStyle(name="CellHead", fontName="Arial-Bold", fontSize=8.4, leading=10.5, textColor=colors.white))
styles.add(ParagraphStyle(name="Cell", fontName="Arial", fontSize=7.7, leading=10, textColor=TEXT))
styles.add(ParagraphStyle(name="CellBold", fontName="Arial-Bold", fontSize=7.7, leading=10, textColor=TEXT))
styles.add(ParagraphStyle(name="Quote", fontName="Arial", fontSize=11.2, leading=16, textColor=NAVY, leftIndent=12, rightIndent=12, borderColor=ORANGE, borderWidth=2, borderPadding=9, backColor=colors.HexColor("#FFF6EA")))

def P(text, style="BodyTR"):
    return Paragraph(text, styles[style])

def footer(canvas, doc):
    canvas.saveState()
    w, h = A4
    canvas.setStrokeColor(MID)
    canvas.line(18*mm, 15*mm, w-18*mm, 15*mm)
    canvas.setFont("Arial", 8)
    canvas.setFillColor(colors.HexColor("#647486"))
    canvas.drawString(18*mm, 9*mm, "Nakbul - Veri Kullanımı ve Uygulama Mimarisi")
    canvas.drawRightString(w-18*mm, 9*mm, f"Sayfa {doc.page}")
    canvas.restoreState()

def table(data, widths, header=True, font=7.7):
    t = Table(data, colWidths=widths, repeatRows=1 if header else 0, hAlign="LEFT")
    ts = [
        ("VALIGN", (0,0), (-1,-1), "TOP"),
        ("GRID", (0,0), (-1,-1), 0.45, MID),
        ("LEFTPADDING", (0,0), (-1,-1), 6), ("RIGHTPADDING", (0,0), (-1,-1), 6),
        ("TOPPADDING", (0,0), (-1,-1), 6), ("BOTTOMPADDING", (0,0), (-1,-1), 6),
        ("ROWBACKGROUNDS", (0,1 if header else 0), (-1,-1), [colors.white, LIGHT]),
    ]
    if header:
        ts += [("BACKGROUND", (0,0), (-1,0), NAVY), ("TEXTCOLOR", (0,0), (-1,0), colors.white)]
    t.setStyle(TableStyle(ts))
    return t

class ArchitectureDiagram(Flowable):
    def __init__(self, width=170*mm, height=172*mm):
        super().__init__(); self.width=width; self.height=height
    def draw_box(self, c, x, y, w, h, title, lines, fill, stroke=NAVY):
        c.setFillColor(fill); c.setStrokeColor(stroke); c.setLineWidth(1)
        c.roundRect(x,y,w,h,5,fill=1,stroke=1)
        c.setFillColor(NAVY); c.setFont("Arial-Bold",9.5); c.drawCentredString(x+w/2,y+h-14,title)
        c.setFont("Arial",7.8); c.setFillColor(TEXT)
        yy=y+h-28
        for line in lines:
            c.drawCentredString(x+w/2,yy,line); yy-=11
    def arrow(self,c,x1,y1,x2,y2,label=""):
        c.setStrokeColor(colors.HexColor("#72849A")); c.setFillColor(colors.HexColor("#72849A")); c.setLineWidth(1.2)
        c.line(x1,y1,x2,y2)
        import math
        a=math.atan2(y2-y1,x2-x1)
        for d in (2.55,-2.55): c.line(x2,y2,x2+6*math.cos(a+d),y2+6*math.sin(a+d))
        if label:
            c.setFont("Arial",6.8); c.drawCentredString((x1+x2)/2,(y1+y2)/2+4,label)
    def draw(self):
        c=self.canv; W=self.width
        # Roles
        role_w=48*mm; gap=6*mm; y=145*mm
        self.draw_box(c,0,y,role_w,22*mm,"Yük sahibi",["İlan oluşturur","teklifi yönetir"],colors.HexColor("#FFF3E4"),ORANGE)
        self.draw_box(c,role_w+gap,y,role_w,22*mm,"Sürücü",["Yük arar, teklif verir","konum paylaşır"],colors.HexColor("#EAF7EF"),GREEN)
        self.draw_box(c,2*(role_w+gap),y,role_w,22*mm,"Nakliye firması",["Yükleri inceler","teklif sürecini izler"],colors.HexColor("#EEF4FA"),NAVY)
        # UI
        uy=108*mm
        self.draw_box(c,0,uy,W,25*mm,"1. Sunum / Arayüz Katmanı",["Giriş - Kayıt - Paneller - İlan Oluşturma - Yük Detayı", "Teklifler - Profil - Taşıma Takibi"],colors.white)
        for xx in (role_w/2, role_w+gap+role_w/2, 2*(role_w+gap)+role_w/2): self.arrow(c,xx,y,xx,uy+25*mm)
        # business
        by=70*mm
        self.draw_box(c,0,by,W,25*mm,"2. Uygulama ve İş Kuralları Katmanı",["Rol yönlendirme - ilan/teklif yönetimi - fiyat tahmini", "adres/rota işlemleri - bildirim kontrolü - konum servisi"],colors.HexColor("#FFF7EC"),ORANGE)
        self.arrow(c,W/2,uy,W/2,by+25*mm,"kullanıcı işlemi")
        # services
        sy=26*mm; bw=80*mm
        self.draw_box(c,0,sy,bw,30*mm,"3A. Firebase Servisleri",["Authentication: kimlik doğrulama", "Cloud Firestore: veriler", "Güvenlik kuralları: yetki"],colors.HexColor("#EEF4FA"))
        self.draw_box(c,W-bw,sy,bw,30*mm,"3B. Harici HTTPS Servisleri",["Photon / Nominatim: adres", "OSRM / Stadia Maps: rota ve harita", "EPDK: motorin fiyatı"],colors.HexColor("#EEF4FA"))
        self.arrow(c,W/2,by,W/4,sy+30*mm,"okuma/yazma")
        self.arrow(c,W/2,by,3*W/4,sy+30*mm,"HTTPS istekleri")
        # collections
        self.draw_box(c,0,0,W,15*mm,"4. Firestore Veri Yapısı",["users | loads | offers | notifications | active_transports / location_history"],LIGHT)
        self.arrow(c,W/4,sy,W/2,15*mm)

doc = SimpleDocTemplate(OUT, pagesize=A4, rightMargin=18*mm, leftMargin=18*mm, topMargin=18*mm, bottomMargin=20*mm,
                        title="Nakbul Veri Kullanımı ve Uygulama Mimarisi", author="Nakbul Projesi")
story=[]

# Cover
cover = Table([[P("NAKBUL", "TitleTR")],[P("Veri Kullanımı ve Uygulama Mimarisi", "TitleTR")],[Spacer(1,6*mm)],[P("Gizlilik politikasında geçen verilerin hangi amaçla kullanıldığını, uygulamanın teknik mimarisini ve temel veri akışlarını sunumda anlatılabilecek biçimde açıklar.", "SubTitleTR")],[Spacer(1,22*mm)],[P("Sunum anlatım notları", "SubTitleTR")],[P("Android uygulaması | com.bytburak.nakbul", "SubTitleTR")],[P("Hazırlanma tarihi: 16 Aralık 2026", "SubTitleTR")]], colWidths=[174*mm], rowHeights=[16*mm,32*mm,None,None,None,None,None,None])
cover.setStyle(TableStyle([("BACKGROUND",(0,0),(-1,-1),NAVY),("LEFTPADDING",(0,0),(-1,-1),16),("RIGHTPADDING",(0,0),(-1,-1),16),("TOPPADDING",(0,0),(-1,-1),10),("BOTTOMPADDING",(0,0),(-1,-1),10)]))
story += [Spacer(1,8*mm), cover, PageBreak()]

story += [P("1. Nakbul uygulaması ne yapar?", "H1TR"),
P("Nakbul; yük sahibi, sürücü ve nakliye firmalarını aynı platformda buluşturan bir Android yük ilanı ve teklif uygulamasıdır. Yük sahibi taşıma ilanı oluşturur; sürücü veya firma uygun yükleri görüp teklif verir; ilan sahibi teklifi kabul veya reddeder. Kabul edilen taşıma için taraflar konum takibini kullanabilir."),
P("Mimari diyagram nedir?", "H2TR"),
P("Mimari diyagram, uygulamanın parçalarını ve bu parçaların birbirleriyle nasıl veri alışverişi yaptığını gösteren teknik haritadır. Nakbul'da bu harita; kullanıcı ekranlarını, iş kurallarını, Firebase servislerini, harita-rota servislerini ve Firestore veri koleksiyonlarını birlikte gösterir."),
P("Sunumda tek cümlelik özet", "H2TR"),
P("“Nakbul, Android istemcisinin Firebase ve harici harita servisleriyle HTTPS üzerinden haberleştiği, rol tabanlı ve katmanlı bir mobil uygulamadır.”", "Quote"),
Spacer(1,6*mm),
P("Temel kullanıcı rolleri", "H2TR"),
table([[P("Rol","CellHead"),P("Uygulamadaki görevi","CellHead"),P("Görebildiği temel veriler","CellHead")],
       [P("Yük sahibi","CellBold"),P("İlan oluşturur, günceller/siler, gelen teklifleri kabul veya reddeder."),P("Kendi ilanları, ilanlarına gelen teklifler ve kabul edilen taşımanın konumu.")],
       [P("Sürücü","CellBold"),P("Yük arar, teklif verir ve kabul edilen taşıma sırasında konum paylaşabilir."),P("Giriş yapanlara açık yükler, kendi teklifleri ve kendi taşıma kaydı.")],
       [P("Nakliye firması","CellBold"),P("Uygun yükleri inceler ve teklif sürecini yürütür."),P("Giriş yapanlara açık yükler ve kendi teklifleri.")]], [30*mm,70*mm,70*mm])]
story += [PageBreak()]

story += [P("2. Gizlilik politikasındaki veriler ne için kullanılıyor?", "H1TR"),
P("Aşağıdaki tablo, kullanıcıdan veya uygulama işlemlerinden oluşan her veri grubunu amacı, saklandığı yer ve erişebilen taraflarla eşleştirir."),
table([[P("Veri grubu","CellHead"),P("Hangi bilgiler?","CellHead"),P("Ne için kullanılıyor?","CellHead"),P("Nerede / kim görür?","CellHead")],
[P("Hesap ve profil","CellBold"),P("Ad, soyad, telefon, e-posta, rol, kullanıcı kimliği, kayıt tarihi, koşul kabulü."),P("Kayıt, giriş, kullanıcıyı tanıma, rolüne uygun panele yönlendirme ve hesap yönetimi."),P("Firebase Authentication ve users koleksiyonu. Profil verisine kural gereği kullanıcı erişir.")],
[P("Yük ilanı","CellBold"),P("Başlık, açıklama, yük türü, ağırlık, hacim (m³), palet sayısı, araç türü, parsiyel/komple, gümrük durumu, hazır tarih."),P("Taşıma ihtiyacını ayrıntılı tanımlamak ve uygun sürücü/firma ile eşleştirmek."),P("loads koleksiyonu. Giriş yapan kullanıcılar ilanları görebilir; yalnız sahibi değiştirebilir.")],
[P("Güzergâh ve fiyat","CellBold"),P("Kalkış/varış adresi ve koordinatları, mesafe, EPDK motorin değeri, tahmini fiyat aralığı."),P("Haritada rota göstermek, yol mesafesini hesaplamak ve açıklanabilir fiyat tahmini üretmek."),P("İlan belgesinde saklanır; adres ve koordinat harici servislere istek kapsamında gider.")],
[P("Ödeme bilgileri","CellBold"),P("Ödemenin kime ait olduğu, ödeme şartları ve ödeme açıklaması."),P("Tarafların teklif öncesinde ticari koşulları açıkça görmesini sağlamak."),P("loads koleksiyonu; ilanı görebilen giriş yapmış kullanıcılar.")],
[P("Teklifler","CellBold"),P("Tutar, açıklama, durum, ilan kimliği, teklif veren ve ilan sahibi kimlikleri, zamanlar."),P("Teklif oluşturmak, güncellemek ve kabul/ret sürecini izlemek."),P("offers koleksiyonu; yalnız teklifin ilgili tarafları.")],
[P("Bildirimler","CellBold"),P("Alıcı, tür, başlık/metin, ilgili ilan/teklif, okunma durumu ve zaman."),P("Yeni teklif ile kabul/ret olaylarını kullanıcıya bildirmek."),P("notifications koleksiyonu ve cihaz bildirimi; ilgili alıcı.")],
[P("Canlı konum","CellBold"),P("Enlem, boylam, doğruluk, hız, zaman, takip durumu ve konum geçmişi."),P("Kabul edilen taşımanın ilerleyişini göstermek."),P("active_transports/location_history; ilan sahibi ve kabul edilen taşıyıcı.")]], [28*mm,48*mm,52*mm,42*mm])]
story += [PageBreak()]

story += [P("3. Hangi servis ne amaçla kullanılıyor?", "H1TR"),
table([[P("Servis / bileşen","CellHead"),P("Görevi","CellHead"),P("Gönderilen veya işlenen veri","CellHead"),P("Sunumda nasıl anlatılır?","CellHead")],
[P("Firebase Authentication","CellBold"),P("Kullanıcı hesabı oluşturma, e-posta/parola ile giriş ve oturum yönetimi."),P("E-posta, parola ve Firebase kullanıcı kimliği."),P("“Kimlik doğrulamayı hazır ve güvenli bir Firebase servisiyle yapıyoruz.”")],
[P("Cloud Firestore","CellBold"),P("Profil, ilan, teklif, bildirim ve aktif taşıma verilerini gerçek zamanlı saklama."),P("Uygulamadaki işlevler için gerekli kayıtlar."),P("“Merkezi veritabanımız Firestore; ekranlar veriyi buradan anlık okuyor.”")],
[P("Photon / Nominatim","CellBold"),P("Kullanıcının yazdığı adres metnini aramak ve koordinata dönüştürmek."),P("Adres arama metni; bağlantı sırasında IP gibi teknik bilgi."),P("“Adres önerilerini iki açık coğrafi arama servisiyle üretiyoruz.”")],
[P("OSRM","CellBold"),P("İki koordinat arasındaki karayolu rotasını ve mesafesini hesaplamak."),P("Kalkış ve varış koordinatları."),P("“Rota çizgisi ve kilometre hesabı OSRM üzerinden geliyor.”")],
[P("Stadia Maps","CellBold"),P("Haritanın görsel karo katmanlarını ekranda göstermek."),P("Harita karo istekleri, yakınlaştırma ve bölge bilgisi; IP gibi bağlantı verileri."),P("“Haritanın görüntü katmanı Stadia Maps'ten alınıyor.”")],
[P("EPDK API","CellBold"),P("Güncel motorin fiyatını almak; 12 saatlik yerel önbellekle fiyat tahminine katmak."),P("İl plaka kodu; dönen motorin fiyatı ve geçerlilik tarihi."),P("“Tahmini fiyat, mesafeyle birlikte güncel motorin değerini de kullanıyor.”")],
[P("Android konum servisi","CellBold"),P("Kabul edilen taşıma aktifken sürücünün konumunu ön planda güncellemek."),P("GPS konumu, doğruluk, hız ve zaman."),P("“Konum sürekli gizlice değil, aktif taşıma için ön plan servisiyle işleniyor.”")]], [33*mm,47*mm,45*mm,45*mm])]
story += [Spacer(1,5*mm), P("Önemli ayrım", "H2TR"), P("Haritada bir adres seçmek için kullanılan kalkış/varış koordinatları ile sürücünün gerçek zamanlı cihaz konumu farklı veri türleridir. İlki rota kurmak içindir; ikincisi yalnız kabul edilmiş taşımanın takibi içindir.", "Quote"), PageBreak()]

story += [P("4. İzinler neden isteniyor?", "H1TR"),
P("AndroidManifest dosyasında altı izin tanımlıdır. İzin istemek, verinin her zaman kullanıldığı anlamına gelmez; uygulama özelliği çalıştığında ve gerekli koşullarda kullanılır."),
table([[P("Android izni","CellHead"),P("Kullanım amacı","CellHead"),P("Kullanıcıya açıklama","CellHead")],
[P("INTERNET","CellBold"),P("Firebase, harita, adres, rota ve EPDK servislerine bağlanmak."),P("Uygulamanın çevrim içi özelliklerinin çalışması için gereklidir.")],
[P("ACCESS_COARSE_LOCATION","CellBold"),P("Yaklaşık cihaz konumuna erişmek."),P("Konum takibinde düşük hassasiyet seçeneğini destekler.")],
[P("ACCESS_FINE_LOCATION","CellBold"),P("Kabul edilen taşıma sırasında hassas konumu almak."),P("Sürücü izin verirse aktif taşımanın konumu güncellenir.")],
[P("FOREGROUND_SERVICE","CellBold"),P("Kullanıcıya görünür bir ön plan hizmeti çalıştırmak."),P("Takip çalışırken kalıcı bir sistem bildirimi gösterilir.")],
[P("FOREGROUND_SERVICE_LOCATION","CellBold"),P("Konum kullanan ön plan servisini Android kurallarına uygun çalıştırmak."),P("Canlı taşıma takibinin teknik iznidir.")],
[P("POST_NOTIFICATIONS","CellBold"),P("Yeni teklif, kabul/ret ve takip durumu bildirimlerini göstermek."),P("Android 13 ve üzerinde kullanıcı onayı gerekir.")]], [48*mm,63*mm,59*mm]),
Spacer(1,7*mm), P("Gizlilik açısından sınır", "H2TR"), P("Projede arka plan konumu (ACCESS_BACKGROUND_LOCATION) izni tanımlı değildir. Konum paylaşımı, DriverLocationService adlı görünür ön plan servisi üzerinden tasarlanmıştır.", "Quote"), PageBreak()]

story += [P("5. Nakbul mimari diyagramı", "H1TR"),
P("Diyagram yukarıdan aşağıya okunur: kullanıcı bir ekranda işlem yapar; uygulama iş kurallarını uygular; ardından Firebase'e veri yazar/okur veya harici servise HTTPS isteği gönderir."), Spacer(1,3*mm), ArchitectureDiagram(), PageBreak()]

story += [P("6. Katmanlar ve kod karşılıkları", "H1TR"),
table([[P("Katman","CellHead"),P("Projeden örnekler","CellHead"),P("Sorumluluk","CellHead")],
[P("Arayüz / Activity","CellBold"),P("MainActivity, LoginActivity, RegisterActivity; Driver/Company/OwnerDashboardActivity; CreateLoadActivity, LoadDetailActivity, OwnerOffersActivity, DriverOffersActivity, TransportTrackingActivity."),P("Kullanıcı girdisini almak, bilgiyi göstermek ve kullanıcıyı rolüne uygun akışa yönlendirmek.")],
[P("Uygulama mantığı","CellBold"),P("İlan doğrulamaları, fiyat tahmini, teklif durumları, rol kontrolleri ve ekran akışları."),P("Veri gönderilmeden önce kuralları uygulamak ve iş sürecini yönetmek.")],
[P("Arka plan işlemleri","CellBold"),P("DriverLocationService, NotificationCheckWorker, FirestoreNotificationManager, NakbulApplication."),P("Konum güncelleme, bildirim kontrolü, bildirim kanalları ve uygulama başlangıç hazırlıkları.")],
[P("Firebase veri katmanı","CellBold"),P("Firebase Authentication; users, loads, offers, notifications, active_transports ve location_history."),P("Kimliği doğrulamak, veriyi saklamak, gerçek zamanlı dinlemek ve güvenlik kurallarıyla erişimi sınırlandırmak.")],
[P("Harici servis katmanı","CellBold"),P("Photon, Nominatim, OSRM, Stadia Maps ve EPDK."),P("Adres arama, rota/mesafe, harita görünümü ve motorin fiyatı sağlamak.")]], [34*mm,71*mm,65*mm]),
Spacer(1,6*mm), P("Neden katmanlı?", "H2TR"),
P("Katmanlı yaklaşım, ekranları veri servislerinden ayırır; bir servis değiştiğinde tüm ekranları baştan yazma ihtiyacını azaltır. Ayrıca güvenlik, test ve bakım sorumluluklarını daha anlaşılır hâle getirir.")]
story += [PageBreak()]

story += [P("7. Temel veri akışları", "H1TR"),
P("A. Kayıt ve giriş", "H2TR"),
P("1) Kullanıcı kayıt formunu doldurur. 2) E-posta ve parola Firebase Authentication'a gönderilir. 3) Oluşan kullanıcı kimliğiyle profil bilgileri users koleksiyonuna yazılır. 4) Girişte rol okunur ve kullanıcı uygun panele yönlendirilir."),
P("B. İlan oluşturma ve fiyat tahmini", "H2TR"),
P("1) Yük sahibi yük ve ödeme ayrıntılarını girer. 2) Adres metni Photon/Nominatim ile koordinata çevrilir. 3) OSRM rota ve kilometre üretir. 4) EPDK'dan motorin fiyatı alınır; ulaşılamazsa önbellek veya mesafe bazlı yedek hesap kullanılır. 5) Tahmini fiyat aralığı ve ilan loads koleksiyonuna kaydedilir."),
P("C. Teklif ve bildirim", "H2TR"),
P("1) Sürücü/firma bir ilana teklif verir. 2) Teklif offers koleksiyonuna yazılır. 3) İlan sahibine notifications kaydı ve cihaz bildirimi oluşturulur. 4) İlan sahibi kabul veya ret verdiğinde teklif durumu güncellenir ve teklif verene bildirim gösterilir."),
P("D. Canlı taşıma takibi", "H2TR"),
P("1) Bir teklif kabul edilir ve kabul edilen taşıyıcı belirlenir. 2) Sürücü konum izni vererek ön plan takibini başlatır. 3) Son konum active_transports belgesine, geçmiş noktalar location_history alt koleksiyonuna yazılır. 4) Güvenlik kuralı bu veriyi yalnız ilan sahibi ve kabul edilen taşıyıcıya açar."),
Spacer(1,5*mm), P("Akışların ortak güvenlik noktası", "H2TR"),
P("Her kritik işlemde kullanıcı oturumu ve belge sahipliği kontrol edilir. Veriler internet üzerinden HTTPS ile iletilir; Firestore kuralları, istemci ekranından bağımsız ikinci bir erişim kontrolü sağlar.", "Quote"), PageBreak()]

story += [P("8. Güvenlik ve gizlilik yaklaşımı", "H1TR"),
table([[P("Kontrol","CellHead"),P("Nakbul'daki karşılığı","CellHead"),P("Sağladığı yarar","CellHead")],
[P("Kimlik doğrulama","CellBold"),P("Firebase Authentication ile e-posta/parola oturumu."),P("Anonim kişilerin korunan uygulama verilerine erişmesini engeller.")],
[P("Rol ve sahiplik","CellBold"),P("İlanı yalnız sahibi değiştirir; teklif yalnız ilgili taraflarca görülür/yönetilir."),P("Kullanıcıların birbirinin özel işlem verilerine erişmesini sınırlar.")],
[P("Konum erişimi","CellBold"),P("Aktif taşıma konumunu yalnız ilan sahibi ve kabul edilen taşıyıcı okur."),P("Hassas konumun gereksiz kullanıcılarla paylaşılmasını önler.")],
[P("Aktarım güvenliği","CellBold"),P("Firebase ve dış servis bağlantıları HTTPS kullanır."),P("Verinin ağ üzerinde korunmasına yardımcı olur.")],
[P("Veri minimizasyonu","CellBold"),P("İşlev için gerekli hesap, ilan, teklif ve takip alanları işlenir."),P("Gereksiz kişisel veri toplama riskini azaltır.")],
[P("Silme ve düzeltme","CellBold"),P("Profil üzerinden hesap işlemi veya burakyagizturkmen@hotmail.com adresine talep."),P("Kullanıcıya verisi üzerinde kontrol sağlar.")]], [40*mm,68*mm,62*mm]),
Spacer(1,7*mm), P("Sunumda dikkat edilecek ifade", "H2TR"),
P("“Uygulama hiçbir kişisel veri toplamıyor” demek doğru değildir. Doğru ifade şudur: “Nakbul yalnız işlevleri için gerekli verileri işler; erişimi kullanıcı rolü ve işlem ilişkisine göre sınırlar.”", "Quote"),
PageBreak()]

story += [P("9. Sunumda kullanabileceğin 3 dakikalık anlatım", "H1TR"),
P("“Nakbul, yük sahibiyle sürücü veya nakliye firmasını buluşturan bir Android uygulamasıdır. Uygulamada üç temel rol bulunur. Yük sahibi ilan oluşturur, sürücü ve firma ilanları görerek teklif verir. İlan sahibi teklifi kabul veya reddeder.”"),
P("“Gizlilik politikasında verileri amaçlarına göre ayırdık. Hesap bilgileri kayıt ve giriş için, ilan bilgileri taşıma ihtiyacını tanımlamak için, teklif bilgileri taraflar arasındaki fiyat sürecini yönetmek için kullanılır. Konum verisi ise yalnız kabul edilmiş aktif taşımanın takibi için işlenir.”"),
P("“Mimarimiz dört seviyede açıklanabilir. En üstte kullanıcı rolleri ve Android ekranları var. İkinci katmanda ilan, teklif, fiyat, bildirim ve konum gibi iş kuralları bulunuyor. Üçüncü katmanda Firebase ile harici servisler var. Firebase Authentication kimliği doğruluyor; Firestore verileri tutuyor. Photon ve Nominatim adres arıyor, OSRM rotayı hesaplıyor, Stadia Maps haritayı gösteriyor, EPDK ise güncel motorin fiyatını sağlıyor. En altta Firestore koleksiyonlarımız bulunuyor.”"),
P("“Güvenlik tarafında sadece giriş yapmış kullanıcılar işlem yapabiliyor. İlanı yalnız sahibi değiştirebiliyor, teklifleri ilgili taraflar görebiliyor ve canlı konum yalnız ilan sahibi ile kabul edilen taşıyıcıya açılıyor. Servislerle iletişim HTTPS üzerinden yürütülüyor.”"),
P("Muhtemel sorular ve kısa cevaplar", "H2TR"),
table([[P("Soru","CellHead"),P("Kısa cevap","CellHead")],
[P("Neden Firebase?","CellBold"),P("Kimlik doğrulama ve gerçek zamanlı veritabanını hızlı, bütünleşik ve güvenlik kurallarıyla sunuyor.")],
[P("Konum sürekli izleniyor mu?","CellBold"),P("Hayır. Konum, kabul edilmiş taşıma için sürücünün başlattığı görünür ön plan servisi sırasında işleniyor.")],
[P("Fiyat kesin ücret mi?","CellBold"),P("Hayır. Mesafe, motorin, tonaj, hacim ve araç türüne dayalı tahmini bir aralıktır; tarafların teklif süreci devam eder.")],
[P("Harici servislere ne gidiyor?","CellBold"),P("Adres arama metni veya rota için koordinatlar; bağlantı sırasında servisler IP gibi teknik bilgileri işleyebilir.")],
[P("Veriyi kim silebilir?","CellBold"),P("Kullanıcı hesap silme talebi oluşturabilir; ilgili hesap ve ilişkili veriler politika ve yasal gerekliliklere göre silinir.")]], [58*mm,112*mm]),
Spacer(1,7*mm), P("Kapanış cümlesi", "H2TR"),
P("“Sonuç olarak Nakbul, kişisel ve operasyonel verileri belirli amaçlarla işleyen; rol tabanlı erişim, Firebase güvenlik kuralları ve HTTPS iletişimi kullanan katmanlı bir mobil uygulamadır.”", "Quote")]

doc.build(story, onFirstPage=footer, onLaterPages=footer)
print(OUT)
