package ihh.neotpa;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public class TPAManager {
    private static final int MESSAGE_COLOR = 0x66FFE6;
    private static final int TICKS_PER_SECOND = 20;
    private static final LinkedList<TPARequest> REQUESTS = new LinkedList<>();
    private static final List<Countdown> COUNTDOWNS = new ArrayList<>();

    private record Countdown(TPARequest request, int finishTick) {}

    static int sendRequest(TPARequest request) {
        ServerPlayer sender = request.getSender();
        ServerPlayer receiver = request.getReceiver();
        if (sender == receiver) {
            return fail(sender, "request.self", "Choose another player for the teleport request.");
        }
        for (TPARequest pending : REQUESTS) {
            if (pending.getSender() == sender && pending.getReceiver() == receiver
                    && pending.getClass() == request.getClass()) {
                return fail(sender, "request.duplicate", "You already sent that request to %s.", name(receiver));
            }
        }

        REQUESTS.addFirst(request);
        boolean here = request instanceof TPARequest.Here;
        actionBar(sender, here
                ? message("tpahere.sent.0", "You asked %s to teleport to you.", name(receiver))
                : message("tpa.sent.0", "You asked to teleport to %s.", name(receiver)));
        MutableComponent invitation = here
                ? message("tpahere.received.0", "%s asks you to teleport to them.", name(sender))
                : message("tpa.received.0", "%s asks to teleport to you.", name(sender));
        receiver.sendSystemMessage(invitation
                .append(" ")
                .append(button("accept", "[Accept]", "/neotpa:respond " + request.getId() + " accept"))
                .append(" ")
                .append(button("deny", "[Deny]", "/neotpa:respond " + request.getId() + " deny")));
        return 1;
    }

    static int respond(ServerPlayer receiver, @Nullable ServerPlayer sender, @Nullable UUID id, boolean accept) {
        TPARequest request = findRequest(sender, receiver, id);
        if (request == null) {
            return fail(receiver, "request.unavailable", "That teleport request is no longer available.");
        }

        sender = request.getSender();
        if (accept) {
            if (!NeoTPAConfig.ALLOW_CROSS_DIMENSIONS.get() && sender.level() != receiver.level()) {
                return fail(receiver, "tpaccept.failure_dimension", "You and %s must be in the same dimension.", name(sender));
            }
            for (Countdown countdown : COUNTDOWNS) {
                if (countdown.request().involves(sender) || countdown.request().involves(receiver)) {
                    return fail(receiver, "countdown.busy", "A teleport countdown is already in progress.");
                }
            }
            REQUESTS.remove(request);
            int countdownSeconds = NeoTPAConfig.COUNTDOWN_SECONDS.get();
            int finishTick = receiver.serverLevel().getServer().getTickCount() + countdownSeconds * TICKS_PER_SECOND;
            COUNTDOWNS.add(new Countdown(request, finishTick));
            showCountdown(request, countdownSeconds);
        } else {
            REQUESTS.remove(request);
            actionBar(sender, message("tpdeny.success_from", "%s denied your teleport request.", name(receiver)));
            actionBar(receiver, message("tpdeny.success_to", "You denied %s's teleport request.", name(sender)));
        }
        return 1;
    }

    static int tpCancel(ServerPlayer sender, @Nullable ServerPlayer receiver) {
        TPARequest request = findRequest(sender, receiver, null);
        if (request == null) {
            return fail(sender, "tpcancel.failure_no_tpa", "You have no matching outgoing teleport request.");
        }

        REQUESTS.remove(request);
        receiver = request.getReceiver();
        actionBar(sender, message("tpcancel.success_from", "You cancelled your teleport request to %s.", name(receiver)));
        actionBar(receiver, message("tpcancel.success_to", "%s cancelled their teleport request.", name(sender)));
        return 1;
    }

    static void tick(ServerTickEvent.Post event) {
        int now = event.getServer().getTickCount();
        var iterator = COUNTDOWNS.iterator();
        while (iterator.hasNext()) {
            Countdown countdown = iterator.next();
            TPARequest request = countdown.request();
            ServerPlayer sender = request.getSender();
            ServerPlayer receiver = request.getReceiver();
            if (!sender.isAlive() || !receiver.isAlive()
                    || (!NeoTPAConfig.ALLOW_CROSS_DIMENSIONS.get() && sender.level() != receiver.level())) {
                iterator.remove();
                actionBar(sender, interrupted());
                actionBar(receiver, interrupted());
                continue;
            }

            int remaining = countdown.finishTick() - now;
            if (remaining <= 0) {
                iterator.remove();
                request.execute();
                actionBar(sender, message("countdown.complete", "Teleport complete."));
                actionBar(receiver, message("countdown.complete", "Teleport complete."));
            } else if (remaining % TICKS_PER_SECOND == 0) {
                showCountdown(request, remaining / TICKS_PER_SECOND);
            }
        }
    }

    static void playerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            removeRequestsFor(player);
        }
    }

    static void playerCloned(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer player) {
            removeRequestsFor(player);
        }
    }

    private static void removeRequestsFor(ServerPlayer player) {
        REQUESTS.removeIf(request -> request.involves(player));
        COUNTDOWNS.removeIf(countdown -> {
            TPARequest request = countdown.request();
            if (!request.involves(player)) {
                return false;
            }
            ServerPlayer other = request.getSender() == player ? request.getReceiver() : request.getSender();
            actionBar(other, interrupted());
            return true;
        });
    }

    static void serverStopped(ServerStoppedEvent event) {
        REQUESTS.clear();
        COUNTDOWNS.clear();
    }

    @Nullable
    private static TPARequest findRequest(@Nullable ServerPlayer sender, @Nullable ServerPlayer receiver, @Nullable UUID id) {
        for (TPARequest request : REQUESTS) {
            if ((sender == null || request.getSender() == sender)
                    && (receiver == null || request.getReceiver() == receiver)
                    && (id == null || request.getId().equals(id))) {
                return request;
            }
        }
        return null;
    }

    private static void showCountdown(TPARequest request, int seconds) {
        ServerPlayer sender = request.getSender();
        ServerPlayer receiver = request.getReceiver();
        actionBar(sender, message("countdown.sender", "%s accepted. Teleport in %s s", name(receiver), seconds));
        actionBar(receiver, message("countdown.receiver", "Accepted %s's request. Teleport in %s s", name(sender), seconds));
    }

    private static Component interrupted() {
        return message("countdown.interrupted", "Teleport cancelled.");
    }

    private static int fail(ServerPlayer player, String key, String fallback, Object... args) {
        actionBar(player, message(key, fallback, args));
        return 0;
    }

    private static void actionBar(ServerPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }

    private static MutableComponent message(String key, String fallback, Object... args) {
        return Component.translatableWithFallback("commands.neotpa." + key, fallback, args)
                .withStyle(style -> style.withColor(MESSAGE_COLOR));
    }

    private static Component button(String key, String fallback, String command) {
        return message("button." + key, fallback)
                .withStyle(style -> style.withUnderlined(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    private static String name(ServerPlayer player) {
        return player.getGameProfile().getName();
    }
}
