package com.nsoz.friendchat;

import com.nsoz.constants.CMD;
import com.nsoz.model.Char;
import com.nsoz.network.AbsService;
import com.nsoz.network.Message;
import com.nsoz.util.Log;
import java.io.DataOutputStream;
import java.io.IOException;

public class FriendChatService extends AbsService {
    private Char owner;

    public FriendChatService(Char owner) {
        this.owner = owner;
    }

    public void chat(String senderName, String text) {
        try {
            Message ms = new Message(CMD.CHAT_FRIEND);
            DataOutputStream ds = ms.writer();
            ds.writeUTF(senderName);
            ds.writeUTF(text);
            ds.flush();
            sendMessage(ms);
        } catch (IOException ex) {
            Log.error("sendFriendChatMessage error: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void sendMessage(Message ms) {
        owner.getService().sendMessage(ms);
        for (com.nsoz.model.Friend friend : owner.getFriends()) {
            Char friendChar = owner.findCharByName(friend.name);
            if (friendChar != null) {
                friendChar.getService().sendMessage(ms);
            }
        }
    }
}
