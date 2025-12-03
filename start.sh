#!/bin/bash

BACKEND_DIR="./backend/getrich"
FRONTEND_DIR="./frontend/React-app"

# Write .env
cat > "$FRONTEND_DIR/.env" <<EOL
VITE_CLERK_PUBLISHABLE_KEY=pk_test_YnVzeS16ZWJyYS0yMy5jbGVyay5hY2NvdW50cy5kZXYk
EOL
export GEMINI_API_KEY=AIzaSyAJkcbg2QR01PYD5PcZKJF-2ume1goZAJk
echo "wrote environment!"

# Start backend in background
cd "$BACKEND_DIR" || exit
SPRING_PROFILES_ACTIVE=coder ./mvnw spring-boot:run > backend.log 2>&1 &
echo "Backend starting (PID: $!) - logs in backend/getrich/backend.log"


# Wait for backend
echo "Waiting for backend..."
for i in {1..30}; do
  if curl -s http://localhost:8080/api/health >/dev/null 2>&1; then
    echo "Backend ready!"
    break
fi
  echo "Waiting... ($i/30)"
  sleep 2
done

# Start frontend (foreground so you see output)
cd - > /dev/null
cd "$FRONTEND_DIR" || exit
echo "intalling frontend..."
sleep 1
npm install
sleep 1
echo "running frontend.."
npm run dev