"""tools/i18n_en.tsv (한국어<TAB>English) → index.html 안의 I18N_EN 표를 다시 만들어요.
문구를 고치거나 추가한 뒤:  python3 tools/build_i18n.py && python3 tools/fonts.py <woff2 폴더>
{n}=숫자, {s}=아무 글자, {m}=월(영어 달 이름으로 바뀜). 영어 쪽은 $1, $2…로 순서대로 받아요."""
import json, os, re
ROOT=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A=os.path.join(ROOT,'app/src/main/assets/index.html')
rows=[]
for line in open(os.path.join(ROOT,'tools/i18n_en.tsv'),encoding='utf-8'):
    line=line.rstrip('\n')
    if not line or line.startswith('#') or '\t' not in line: continue
    ko,en=line.split('\t',1)
    if not ko: continue
    toks=re.split(r'(\{[nsm]\})',ko);src='';m=0;g=0
    for k,t in enumerate(toks):
        if t=='{n}':g+=1;src+=r'(−?[\d,]+)'
        elif t=='{m}':g+=1;m=g;src+=r'(\d{1,2})'
        elif t=='{s}':g+=1;src+=(r'([^<>]*)' if k>=len(toks)-2 else r'([^<>]*?)')
        else: src+=re.escape(t)
    if re.match('[가-힣]',ko): src=r'(?<![가-힣])'+src
    elif re.match(r'[\d{]',ko): src=r'(?<![\d,.−-])'+src
    if re.search('[가-힣]$',ko): src+=r'(?![가-힣])'
    rows.append((len(re.sub(r'\{[nsm]\}','',ko)),src,en,m))
rows.sort(key=lambda r:-r[0])
data=json.dumps([[s,e,m] for _,s,e,m in rows],ensure_ascii=False,separators=(',',':'))
s=open(A,encoding='utf-8').read()
new=f'/*I18N-START*/const I18N_EN={data};/*I18N-END*/'
if '/*I18N-START*/' in s: s=re.sub(r'/\*I18N-START\*/.*?/\*I18N-END\*/',lambda _:new,s,count=1,flags=re.S)
else: raise SystemExit('I18N marker missing in index.html')
open(A,'w',encoding='utf-8').write(s)
print('entries',len(rows))
