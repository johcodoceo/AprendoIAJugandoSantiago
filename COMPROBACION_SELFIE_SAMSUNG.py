"""Comprobaciones estáticas del flujo selfie CameraX (no prueba cámara real)."""
from pathlib import Path
from xml.etree import ElementTree as ET
r=Path(__file__).resolve().parent
src=r/'app/src/main/java/cl/triskeledu/aprendoia'
ui=(src/'ui/screen/SelfieTouristScreen.kt').read_text()
camera=(src/'ui/screen/SelfieCameraCapture.kt').read_text()
store=(src/'platform/SelfiePhotoStore.kt').read_text()
vm=(src/'ui/viewmodel/SelfieViewModel.kt').read_text()
validator=(src/'platform/SelfiePhotoValidator.kt').read_text()
manifest=(r/'app/src/main/AndroidManifest.xml').read_text()
checks={
 'Selfie integrada en CameraX': 'SelfieCameraCapture(' in ui and 'ImageCapture' in camera,
 'No abre Cámara Samsung mediante Intent externo': 'ActivityResultContracts.TakePicture()' not in ui and 'Intent(MediaStore.ACTION_IMAGE_CAPTURE)' not in camera,
 'Vista previa ligada al ciclo de vida': 'bindToLifecycle' in camera and 'onDispose' in camera,
 'Cambio frontal / trasera': 'LENS_FACING_FRONT' in camera and 'LENS_FACING_BACK' in camera,
 'Captura fotografía temporal': 'ImageCapture.OutputFileOptions.Builder(file)' in camera and 'reserveImageFile()' in camera,
 'FileProvider correcto': 'FileProvider.getUriForFile' in store and 'androidx.core.content.FileProvider' in manifest,
 'Solo publica fotografía después de validarla': vm.index('photoValidator.verify') < vm.index('photoStore.publish') < vm.index('repository.awardValidated'),
 'Separación de QR y rostro': 'faceFound && qrResult == QrResult.MATCH' in validator,
 'Análisis de imagen grande escalada': 'inSampleSize' in validator and 'InputImage.fromBitmap(bitmap, 0)' in validator,
 'Alternativa de galería': 'ActivityResultContracts.PickVisualMedia()' in ui,
 'Conserva GPS v2': 'requestLocationUpdates' in (src/'platform/DeviceLocation.kt').read_text(),
 'Conserva Room v9': 'version = 9' in (src/'data/local/AppDatabase.kt').read_text(),
 'Versión actualizada': 'versionCode = 19' in (r/'app/build.gradle.kts').read_text(),
}
ET.parse(r/'app/src/main/AndroidManifest.xml')
ET.parse(r/'app/src/main/res/xml/selfie_file_paths.xml')
for label, value in checks.items():
 assert value, label
 print('OK:',label)
print(len(checks),'comprobaciones estáticas; queda pendiente compilar y probar en Samsung.')
