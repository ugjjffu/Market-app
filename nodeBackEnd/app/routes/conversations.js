const express= require("express");
const router=express.Router();
const Conversation=require("../model/Conversation")
router.use(express.json());
router.post("/",async (req,res)=>{
    const newConversation = new Conversation({
        members: [req.body.senderAccount,req.body.receiverAccount],
    })
    try{
        const savedConversation = await newConversation.save();
        res.status(200).json(savedConversation)
    }catch(err){
        res.status(500).json(err)
    }
})
//:symbolXX refer to router params which name is XX
router.get("/:userAccount",async (req,res)=>{
    try{
    console.log(req.params.userAccount);
    const conversation=await Conversation.find({
        members: {$in: [req.params.userAccount]}
    });
    res.status(200).send(conversation);
    }catch(err){
        console.log(err);
        res.status(500).json(err)
    }
})

module.exports = router;