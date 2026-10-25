"""Comprobaciones locales para el flujo de selfie QR. No prueban ML Kit en Android."""
from pathlib import Path
import re
from xml.etree import ElementTree as ET
from cv2 import QRCodeDetector, imread

root = Path(__file__).resolve().parent
src = root / 'app/src/main/java/cl/triskeledu/aprendoia'
v = (src / 'platform/SelfiePhotoValidator.kt').read_text()
u = (src / 'ui/screen/SelfieTouristScreen.kt').read_text()
vm = (src / 'ui/viewmodel/SelfieViewModel.kt').read_text()
g = (root / 'app/build.gradle.kts').read_text()
repository = (src / 'data/repository/SelfieRepository.kt').read_text()
db = (src / 'data/local/AppDatabase.kt').read_text()
checks = {
    'El QR no sustituye la detección del rostro': 'faceFound && qrResult == QrResult.MATCH' in v,
    'El código debe corresponder al lugar': 'QrContentRules.matches' in v,
    'Recortes solapados': all(x in v for x in ['.65f', '.35f', '.15f', '.85f']),
    'Corrección espejo': 'setScale(-1f, 1f)' in v and 'mirrored' in v,
    'Corrige orientación EXIF': 'ExifInterface' in v and 'TAG_ORIENTATION' in v,
    'Límite memoria de fotos grandes': '4096' in v and 'inSampleSize' in v,
    'Mensajes distintos de fallo': all(x in v for x in ['no se pudo leer', 'no corresponde', 'no se detectó un rostro']),
    'Cierra detectores MLKit': 'faces.close()' in v and 'codes.close()' in v,
    'Puntos solo tras validar': vm.index('photoValidator.verify') < vm.index('photoStore.publish') < vm.index('repository.awardValidated'),
    'Recompensas sin duplicados': 'dao.alreadyRewarded(playerId, pointId)' in repository,
    'Guía de captura mejorada': 'un cuarto del ancho' in u,
    'GPS v2 presente': 'requestLocationUpdates' in (src/'platform/DeviceLocation.kt').read_text(),
    'Room versión 9 conserva los datos': 'version = 9' in db,
    'Dependencia EXIF': 'androidx.exifinterface:exifinterface:1.3.7' in g,
    'Version Android actualizada': 'versionCode = 19' in g,
}
ET.parse(root / 'app/src/main/AndroidManifest.xml')
for key, condition in checks.items():
    assert condition, key
    print('OK:',key)

code = root/'QR_PRUEBA/QR_01_Plaza_de_Armas.png'
result = QRCodeDetector().detectAndDecode(imread(str(code)))[0]
assert '"pointId":1' in result and '"code":"demo-santiago-ia-01"' in result
print('OK: imagen QR académica original sigue siendo legible')
print(f'{len(checks) + 1} verificaciones locales, sin compilación Android ni prueba en Samsung')
