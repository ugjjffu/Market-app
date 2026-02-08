const { createServer } = require("http");
const { Server } = require("socket.io");
const app=require('express')();
const server = createServer(app);
const io = new Server(server, {
  cors: {
    origin: "*", // Allow all origins for development
    methods: ["GET", "POST", "PUT", "DELETE", "OPTIONS"],
    allowedHeaders: ["Content-Type", "Authorization"]
  }
});

// Event handler for new connections
io.on('connection', (socket) => {
  console.log('a user connected');
});

// Listen on a port
const PORT = 15000;
server.listen(PORT, () => {
  console.log(`Server running on port ${PORT}`);
});