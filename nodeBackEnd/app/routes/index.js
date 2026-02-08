const { createServer } = require("http");
const { Server } = require("socket.io");
const conversations = require('./conversations'); // Fixed the typo here
const messages = require('./messages');
const express = require('express');
const cors = require('cors');
const mongoose = require('mongoose'); // Import mongoose

const app = express();
const PORT = 15000;

// Connect to MongoDB
mongoose.connect('mongodb://localhost:10000/test', { useNewUrlParser: true, useUnifiedTopology: true })
  .then(() => console.log('MongoDB connected'))
  .catch(err => console.error('MongoDB connection error:', err));

// Middleware
app.use(express.json()); // Make sure to parse JSON bodies
app.use('/api/conversation', conversations);
app.use('/api/message', messages); // Fixed the route here
app.use(cors()); // Enable CORS for all routes
app.use((req, res, next) => {
  // Set the custom header for all responses
  res.setHeader('X-Custom-Header', 'Hello World');
  
  // Continue to the next middleware
  next();
});
// Create HTTP server
const server = createServer(app);

// Configure Socket.IO with CORS
const io = new Server(server, {
  cors: {
    origin: "*", // Allow all origins for development
    methods: ["GET", "POST", "PUT", "DELETE", "OPTIONS"],
    allowedHeaders: ["Content-Type", "Authorization"]
  }
});

// Event handler for new connections
io.on('connection', (socket) => {
  //define event listener
    // 注册to-server事件，接收客户端向服务端发送的数据
    socket.on('to-server', (data) => {
      console.log('客户端说： ' + data);
      // 向对应的客户端发送数据
      socket.emit('to-client', data);
      // 向所有在线的客户端发送数据
      // io.emit('to-client','我是服务端数据')
    });
    socket.on('disconnect', () => {
      console.log('一个客户端离开')
    });
  console.log('a user connected');
});
// Listen on a port
server.listen(PORT, () => {
  console.log(`Server running on port ${PORT}`);
});