from pathlib import Path
import html
import re
import shutil

from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.utils import ImageReader
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak, Image, KeepTogether

ROOT = Path(__file__).resolve().parents[2]
SOURCE = ROOT / 'reports' / 'Nakbul_Hafta6_Final_Raporu.md'
OUTPUT = ROOT / 'output' / 'pdf' / 'Nakbul_Hafta6_Final_Raporu.pdf'
PROOF = ROOT / 'reports' / 'kanitlar' / 'Play_Console_Kapali_Test_Alpha_10_1_8.png'
TEMP_PROOF = Path(r'C:\Users\BurakYagizTurkmen\AppData\Local\Temp\codex-clipboard-8c4da100-105d-46ce-aec3-1243138123cf.png')
if TEMP_PROOF.exists() and not PROOF.exists():
    shutil.copyfile(TEMP_PROOF, PROOF)

OUTPUT.parent.mkdir(parents=True, exist_ok=True)
pdfmetrics.registerFont(TTFont('ArialTR', r'C:\Windows\Fonts\arial.ttf'))
pdfmetrics.registerFont(TTFont('ArialTR-Bold', r'C:\Windows\Fonts\arialbd.ttf'))
pdfmetrics.registerFontFamily('ArialTR', normal='ArialTR', bold='ArialTR-Bold')

navy = colors.HexColor('#0E2940')
orange = colors.HexColor('#EA7900')
gray = colors.HexColor('#52606D')
styles = {
    'title': ParagraphStyle('title', fontName='ArialTR-Bold', fontSize=20, leading=25, textColor=navy, spaceAfter=15),
    'h2': ParagraphStyle('h2', fontName='ArialTR-Bold', fontSize=12, leading=16, textColor=navy, spaceBefore=13, spaceAfter=6, keepWithNext=True),
    'body': ParagraphStyle('body', fontName='ArialTR', fontSize=9, leading=12.5, textColor=navy, spaceAfter=6),
    'meta': ParagraphStyle('meta', fontName='ArialTR', fontSize=9, leading=11, textColor=navy, spaceAfter=1),
    'small': ParagraphStyle('small', fontName='ArialTR', fontSize=7.5, leading=10.5, textColor=navy, spaceAfter=3),
    'caption': ParagraphStyle('caption', fontName='ArialTR', fontSize=8, leading=11, textColor=gray, spaceBefore=5, spaceAfter=8),
}

def markup(s):
    s = html.escape(s.strip())
    s = re.sub(r'\[([^]]+)\]\((https?://[^)]+)\)', r'<link href="\2" color="#C96A00">\1</link>', s)
    s = re.sub(r'\*\*([^*]+)\*\*', r'<b>\1</b>', s)
    s = re.sub(r'`([^`]+)`', r'<font color="#AD5700">\1</font>', s)
    return s.replace('  ', ' ')

story = []
lines = SOURCE.read_text(encoding='utf-8').splitlines()
i = 0
while i < len(lines):
    line = lines[i].strip()
    if not line:
        i += 1
        continue
    if line.startswith('# '):
        story.append(Paragraph(markup(line[2:]), styles['title']))
        i += 1
        continue
    if line.startswith('## '):
        story.append(Paragraph(markup(line[3:]), styles['h2']))
        i += 1
        continue
    if line.startswith(('**Öğrenci:**', '**Numara:**', '**Proje:**', '**Kaynak kod:**', '**Son kaynak sürümü:**')):
        story.append(Paragraph(markup(line), styles['meta']))
        i += 1
        continue
    if line.startswith('|'):
        rows = []
        while i < len(lines) and lines[i].strip().startswith('|'):
            cells = [c.strip() for c in lines[i].strip().strip('|').split('|')]
            if not all(re.fullmatch(r':?-{3,}:?', c) for c in cells):
                rows.append([Paragraph(markup(c), styles['small']) for c in cells])
            i += 1
        widths = [145, 375] if len(rows[0]) == 2 else [110, 155, 255]
        t = Table(rows, colWidths=widths, repeatRows=1, hAlign='LEFT')
        t.setStyle(TableStyle([
            ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#EAF0F3')),
            ('VALIGN', (0, 0), (-1, -1), 'TOP'),
            ('LINEBELOW', (0, 0), (-1, 0), 0.7, orange),
            ('INNERGRID', (0, 1), (-1, -1), 0.3, colors.HexColor('#D5DDE1')),
            ('LEFTPADDING', (0, 0), (-1, -1), 6),
            ('RIGHTPADDING', (0, 0), (-1, -1), 6),
            ('TOPPADDING', (0, 0), (-1, -1), 5),
            ('BOTTOMPADDING', (0, 0), (-1, -1), 5),
        ]))
        story.append(t)
        story.append(Spacer(1, 7))
        continue
    if line.startswith(('1. ', '2. ', '3. ')):
        story.append(Paragraph(markup(line), styles['body']))
        i += 1
        continue
    para = [line]
    i += 1
    while i < len(lines) and lines[i].strip() and not lines[i].startswith(('#', '|')):
        para.append(lines[i].strip())
        i += 1
    story.append(Paragraph(markup(' '.join(para)), styles['body']))

if PROOF.exists():
    story.append(PageBreak())
    story.append(Paragraph('Ek A - Play Console sürüm kanıtı', styles['h2']))
    story.append(Paragraph('Kapalı test - Alpha kanalında 10 (1.8) sürümü belirli test kullanıcılarına sunulmuştur.', styles['caption']))
    reader = ImageReader(str(PROOF))
    w, h = reader.getSize()
    max_w, max_h = 520, 650
    scale = min(max_w / w, max_h / h)
    story.append(Image(str(PROOF), width=w * scale, height=h * scale))

def page(canvas, doc):
    canvas.saveState()
    width, height = A4
    canvas.setStrokeColor(orange)
    canvas.setLineWidth(1.3)
    canvas.line(38, height - 31, width - 38, height - 31)
    canvas.setFont('ArialTR', 7.5)
    canvas.setFillColor(gray)
    canvas.drawString(38, 27, 'NakBul | 6. Hafta Kapanış Raporu')
    canvas.drawRightString(width - 38, 27, str(doc.page))
    canvas.restoreState()

doc = SimpleDocTemplate(str(OUTPUT), pagesize=A4, leftMargin=38, rightMargin=38, topMargin=49, bottomMargin=44, title='NakBul - 6. Hafta Kapanış Raporu', author='Burak Yağız Türkmen')
doc.build(story, onFirstPage=page, onLaterPages=page)
print(OUTPUT)
