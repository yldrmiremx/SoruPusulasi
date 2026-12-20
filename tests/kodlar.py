from pathlib import Path
import cv2
hedef=Path(__file__).resolve().parents[1]/"app/src/main/assets/qr"
hedef.mkdir(exist_ok=True,parents=True)
for sinav in ("LGS","YKS","KPSS"):
    for n in range(1,11):
        kod=f"{sinav}-{n}"
        uri="sorupusulasi://set/"+kod
        ayar=cv2.QRCodeEncoder_Params()
        ayar.version=3 if kod=="KPSS-10" else 4
        mat=cv2.QRCodeEncoder_create(ayar).encode(uri)
        mat=cv2.copyMakeBorder(mat,3,3,3,3,cv2.BORDER_CONSTANT,value=255)
        img=cv2.resize(mat,None,fx=18,fy=18,interpolation=cv2.INTER_NEAREST)
        assert cv2.QRCodeDetector().detectAndDecode(img)[0]==uri, kod
        (hedef/(kod+".png")).write_bytes(cv2.imencode(".png",img)[1].tobytes())
print("30/30 QR OK")


