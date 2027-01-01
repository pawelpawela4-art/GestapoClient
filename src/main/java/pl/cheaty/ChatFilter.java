package pl.cheaty;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

// Simplified "chat filter": a typed search box inside the chat screen needs its own
// mixin into ChatScreen's widgets, which is a bigger change than fits here. For now
// this toggle declutters chat by dropping system spam (advancements, join/leave) so
// real messages are easier to find; tell me if you want the literal search box instead.
public final class ChatFilter {
    private ChatFilter() {}

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!Cheaty.config.chatFilter || overlay) return true;
            String text = message.getString();
            return !(text.contains("has made the advancement")
                    || text.contains("has completed the challenge")
                    || text.contains("joined the game")
                    || text.contains("left the game"));
        });
    }
}
