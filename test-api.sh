#!/bin/bash

echo "🧪 Testing Chakra ERP Auth Service APIs"
echo "========================================"

BASE_URL="http://localhost:8061/api/v1"

echo ""
echo "1️⃣ Testing Health Check..."
echo "GET $BASE_URL/actuator/health"
curl -s "$BASE_URL/actuator/health" | jq . || echo "Health check failed"
echo ""

echo "2️⃣ Testing User Registration..."
echo "POST $BASE_URL/auth/register"
echo "Request Body:"
cat << 'EOF'
{
  "firstName": "John",
  "lastName": "Doe", 
  "username": "johndoe",
  "email": "john.doe@example.com",
  "phone": "+1234567890",
  "password": "SecurePass123!",
  "confirmPassword": "SecurePass123!",
  "acceptTerms": true,
  "acceptPrivacyPolicy": true
}
EOF

echo ""
echo "Response:"
curl -X POST "$BASE_URL/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "username": "johndoe", 
    "email": "john.doe@example.com",
    "phone": "+1234567890",
    "password": "SecurePass123!",
    "confirmPassword": "SecurePass123!",
    "acceptTerms": true,
    "acceptPrivacyPolicy": true
  }' | jq . || echo "Registration failed"
echo ""

echo "3️⃣ Testing User Login..."
echo "POST $BASE_URL/auth/login"
echo "Request Body:"
cat << 'EOF'
{
  "identifier": "johndoe",
  "password": "SecurePass123!",
  "rememberMe": false
}
EOF

echo ""
echo "Response:"
curl -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "johndoe",
    "password": "SecurePass123!",
    "rememberMe": false
  }' | jq . || echo "Login failed"
echo ""

echo "4️⃣ Testing PIN Status (requires authentication)..."
echo "GET $BASE_URL/pin/status"
echo "Headers: Authorization: Bearer <token>"
echo "Response:"
curl -X GET "$BASE_URL/pin/status" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" | jq . || echo "PIN status check failed"
echo ""

echo "✅ API Testing Complete!"
echo ""
echo "📚 Available Endpoints:"
echo "- POST $BASE_URL/auth/register"
echo "- POST $BASE_URL/auth/login" 
echo "- POST $BASE_URL/auth/refresh"
echo "- POST $BASE_URL/auth/logout"
echo "- GET  $BASE_URL/pin/status"
echo "- POST $BASE_URL/pin/create"
echo "- POST $BASE_URL/pin/verify"
echo "- GET  $BASE_URL/actuator/health"
echo "- GET  $BASE_URL/actuator/info"
echo "- GET  $BASE_URL/actuator/metrics"
