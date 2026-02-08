const express= require("express");
const router=express.Router();
const Message=require("../model/Message")
router.use(express.json());
router.post("/",async (req,res)=>{
    const newMessage= new Message(req,body);
    try{
        const savedMessage=await newMessage.save();
        res.status(200).send(savedMessage);
    }catch(err){
        res.status(500).json(err)
    }
})
// params: conversationId,senderAccount,text
module.exports = router;