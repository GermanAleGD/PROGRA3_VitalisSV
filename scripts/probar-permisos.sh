#!/usr/bin/env bash
# Comprueba los permisos sobre /app/citas segun el rol. La aplicacion debe estar corriendo.
BASE="http://localhost:8080"
PASS="${VITALIS_PASS:-Vitalis2026}"

fila() {  # $1=escenario $2=esperado $3=obtenido
  local res="OK"; [ "$2" != "$3" ] && res="DIFERENTE"
  printf "%-52s esperado %s  obtenido %s  %s\n" "$1" "$2" "$3" "$res"
}

token() {  # extrae el token CSRF de una pagina: $1=archivo de cookies $2=ruta
  curl -s -b "$1" -c "$1" "$BASE$2" | grep -o 'name="_csrf" value="[^"]*"' | head -1 | sed 's/.*value="//;s/"$//'
}

probar() {  # $1=correo $2=esperado al ver /app/citas $3=esperado al cancelar
  local correo="$1" jar t
  jar="$(mktemp)"
  t="$(token "$jar" /login)"
  curl -s -b "$jar" -c "$jar" -o /dev/null -d "username=$correo&password=$PASS&_csrf=$t" "$BASE/login"
  t="$(token "$jar" /app/citas)"
  fila "$correo: ver /app/citas" "$2" \
    "$(curl -s -b "$jar" -o /dev/null -w "%{http_code}" "$BASE/app/citas")"
  fila "$correo: POST cancelar (cita 999999)" "$3" \
    "$(curl -s -b "$jar" -o /dev/null -w "%{http_code}" -X POST -d "_csrf=$t" "$BASE/app/citas/999999/cancelar")"
  rm -f "$jar"
}

fila "Sin sesion: ver /app/citas (redirige al login)" 302 \
  "$(curl -s -o /dev/null -w "%{http_code}" "$BASE/app/citas")"
probar admin@vitalis.test 200 302
probar ana.ramirez@vitalis.test 200 403
probar luis.mendez@correo.test 200 403
