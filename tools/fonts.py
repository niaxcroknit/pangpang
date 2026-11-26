"""화면에 쓰인 글자만 골라 나눔스퀘어 네오 글꼴을 index.html 안에 다시 넣어요.
화면 문구를 바꾸거나 새로 넣은 뒤 실행:  python3 tools/fonts.py <NanumSquareNeo woff2 폴더>
(글꼴 받기: npm pack nanumsquareneo@0.0.5 → package/woff2)"""
import base64, io, os, re, sys
from fontTools import subset
from fontTools.ttLib import TTFont
ROOT=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A=os.path.join(ROOT,'app/src/main/assets')
WOFF=sys.argv[1] if len(sys.argv)>1 else os.path.join(ROOT,'tools/fonts')
html_path=os.path.join(A,'index.html')
html=open(html_path,encoding='utf-8').read()
body=re.sub(r'<style id="fonts">.*?</style>','',html,flags=re.S)
chars=set(body)|set(open(os.path.join(A,'redesign.css'),encoding='utf-8').read())|set(map(chr,range(32,127)))|set('−★☆·×✦…‹›')
def sub(path,keep):
    f=TTFont(path);cmap=f.getBestCmap();have=[c for c in keep if ord(c) in cmap]
    opt=subset.Options();opt.flavor='woff2';opt.layout_features=['*'];opt.name_IDs=['*']
    s=subset.Subsetter(opt);s.populate(text=''.join(have));s.subset(f)
    b=io.BytesIO();f.flavor='woff2';f.save(b);return b.getvalue()
faces=[]
for w,code in [(400,'bRg'),(700,'cBd'),(800,'dEb'),(900,'eHv')]:
    data=sub(os.path.join(WOFF,f'NanumSquareNeoTTF-{code}.woff2'),chars)
    faces.append(f"@font-face{{font-family:'NanumSquareNeo';font-weight:{w};font-display:block;src:url(data:font/woff2;base64,{base64.b64encode(data).decode()}) format('woff2')}}")
block='<style id="fonts">'+'\n'.join(faces)+'</style>'
html=re.sub(r'<style id="fonts">.*?</style>',lambda m:block,html,count=1,flags=re.S)
open(html_path,'w',encoding='utf-8').write(html)
print('chars',len(chars),'index KB',len(html)//1024)
