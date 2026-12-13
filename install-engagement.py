from pathlib import Path
import re
p=Path('docs/index.html')
s=p.read_text(encoding='utf-8')
if 'id="lingo-engagement"' in s: print('Already installed'); exit()
section='''<section id="lingo-engagement" dir="rtl"><h2>ادعم المشروع</h2><p>إذا استفدت من التطبيق، عبّر عن دعمك بضغطة قلب.</p><div class="lingo-metrics"><div class="lingo-metric"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7Z"/><circle cx="12" cy="12" r="3"/></svg><strong id="lingo-views">—</strong><span>الزوار المسجلون</span></div><button id="lingo-heart" class="lingo-metric" type="button" aria-pressed="false" disabled><span id="lingo-heart-icon" aria-hidden="true">♡</span><strong id="lingo-likes">—</strong><span id="lingo-heart-label">أحببت المشروع</span></button></div><p id="lingo-status" role="status">جارٍ الاتصال…</p></section>'''
m=re.search(r'<section\b[^>]*\bid=["\']features["\'][^>]*>',s,re.I)
if not m: raise SystemExit('Features section missing; no changes made')
s=s[:m.start()]+section+s[m.start():]
s=re.sub(r'</head>', '<link rel="stylesheet" href="engagement.css?v=1"></head>',s,count=1,flags=re.I)
s=re.sub(r'</body>', '<script type="module" src="engagement.js?v=1"></script></body>',s,count=1,flags=re.I)
p.write_text(s,encoding='utf-8')
