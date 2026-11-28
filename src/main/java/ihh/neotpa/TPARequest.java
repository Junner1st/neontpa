package ihh.neotpa;

import net.minecraft.server.level.ServerPlayer;

import java.util.Set;
import java.util.UUID;

public abstract sealed class TPARequest permits TPARequest.Normal, TPARequest.Here {
    private final UUID id = UUID.randomUUID();
    private final ServerPlayer sender;
    private final ServerPlayer receiver;

    public TPARequest(ServerPlayer sender, ServerPlayer receiver) {
        this.sender = sender;
        this.receiver = receiver;
    }

    public ServerPlayer getSender() {
        return sender;
    }

    public ServerPlayer getReceiver() {
        return receiver;
    }

    UUID getId() {
        return id;
    }

    boolean involves(ServerPlayer player) {
        return sender == player || receiver == player;
    }

    public abstract void execute();

    public static final class Normal extends TPARequest {
        public Normal(ServerPlayer sender, ServerPlayer receiver) {
            super(sender, receiver);
        }

        @Override
        public void execute() {
            ServerPlayer player = getSender();
            ServerPlayer target = getReceiver();
            player.teleportTo(target.serverLevel(), target.getX(), target.getY(), target.getZ(),
                    Set.of(), player.getYRot(), player.getXRot());
        }
    }

    public static final class Here extends TPARequest {
        public Here(ServerPlayer sender, ServerPlayer receiver) {
            super(sender, receiver);
        }

        @Override
        public void execute() {
            ServerPlayer player = getReceiver();
            ServerPlayer target = getSender();
            player.teleportTo(target.serverLevel(), target.getX(), target.getY(), target.getZ(),
                    Set.of(), player.getYRot(), player.getXRot());
        }
    }
}
