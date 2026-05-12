#!/bin/bash

echo "═══════════════════════════════════════════════════════"
echo "  Test Script - Ejercicio Spring Boot 001"
echo "═══════════════════════════════════════════════════════"
echo ""

BASE_URL="http://localhost:8080/api/users"

echo "📋 Test 1: Petición SIN header x-api-key"
echo "───────────────────────────────────────────────────────"
curl -s -X GET "$BASE_URL" | jq .
echo ""
echo ""

echo "📋 Test 2: Petición CON header x-api-key inválido"
echo "───────────────────────────────────────────────────────"
curl -s -X GET -H "x-api-key: invalid-key-12345" "$BASE_URL" | jq .
echo ""
echo ""

echo "📋 Test 3: Petición CON header x-api-key (simulado como válido)"
echo "───────────────────────────────────────────────────────"
curl -s -X GET -H "x-api-key: my-valid-api-key-token" "$BASE_URL" | jq .
echo ""
echo ""

echo "═══════════════════════════════════════════════════════"
echo "  Tests completados"
echo "═══════════════════════════════════════════════════════"
echo ""
echo "Nota: Reqres.in no requiere autenticación real."
echo "El ejercicio demuestra el flujo de manejo de headers"
echo "y extracción de hints en caso de errores 400/401."
