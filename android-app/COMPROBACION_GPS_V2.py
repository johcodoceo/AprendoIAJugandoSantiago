"""Controles estáticos de integración GPS v2. No ejecutan el GPS Android."""
from pathlib import Path
r = Path(__file__).resolve().parent
src = r/'app/src/main/java/cl/triskeledu/aprendoia'
gps=(src/'platform/DeviceLocation.kt').read_text()
ui=(src/'ui/screen/SantiagoMapScreen.kt').read_text()
gradle=(r/'app/build.gradle.kts').read_text()
manifest=(r/'app/src/main/AndroidManifest.xml').read_text()
checks={
  'Escucha activa Fused': 'client.requestLocationUpdates(request, callback, Looper.getMainLooper())' in gps,
  'Escucha activa NETWORK/GPS': 'manager.requestLocationUpdates(provider' in gps,
  'Cancela Fused al terminar': 'fused?.removeLocationUpdates(callback)' in gps,
  'Cancela Android al terminar': 'manager.removeUpdates(listener)' in gps,
  'Cancela solicitudes al salir del mapa': 'pendingRequest.value?.invoke()' in ui,
  'Tiempo límite global': '50_000L' in gps,
  'Rechaza posiciones antiguas': 'isFresh(location: Location?)' in gps,
  'Permiso fino y aproximado': 'ACCESS_FINE_LOCATION' in manifest and 'ACCESS_COARSE_LOCATION' in manifest,
  'Diagnóstico visible y copiable': 'Copiar diagnóstico' in ui,
  'Ajustes de ubicación accesibles': 'ACTION_LOCATION_SOURCE_SETTINGS' in ui,
  'Room actual continúa en versión 9': 'version = 9' in (src/'data/local/AppDatabase.kt').read_text(),
  'Conserva versión Android compatible': any('versionCode = '+str(v) in gradle for v in (13, 14, 15, 16, 17, 18, 19)),
}
for name, valid in checks.items():
  assert valid, f'FALLO: {name}'
  print('OK:', name)
print(f'{len(checks)} comprobaciones estáticas GPS v2 aprobadas. Requiere prueba en teléfono.')
