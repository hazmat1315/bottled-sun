package works.halden.replay;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The server half: tells clients how far the story has got, and passes on captions from scripts.
 * The recording itself is made by the client, from what it can see anyway.
 */
@Mod(HaldenReplay.ID)
public final class HaldenReplay {
    public static final String ID = "haldenreplay";
    private static final int EVERY = 200;

    private final MarksReader reader = new MarksReader();
    private Marks last = Marks.NONE;

    public HaldenReplay(IEventBus modBus) {
        modBus.addListener((RegisterPayloadHandlersEvent e) -> {
            PayloadRegistrar r = e.registrar("1").optional();
            r.playToClient(Marks.TYPE, Marks.CODEC, (m, ctx) -> Inbox.marks.accept(m));
            r.playToClient(Line.TYPE, Line.CODEC, (l, ctx) -> Inbox.line.accept(l));
        });
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::login);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> last = Marks.NONE);
        NeoForge.EVENT_BUS.addListener(HaldenReplay::commands);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    private void tick(ServerTickEvent.Post e) {
        if (e.getServer().getTickCount() % EVERY != 0 || e.getServer().getPlayerCount() == 0) return;
        Marks now = reader.read(e.getServer());
        if (now.equals(last)) return;
        last = now;
        for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) if (p.connection.hasChannel(Marks.TYPE)) PacketDistributor.sendToPlayer(p, now);
    }

    private void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.connection.hasChannel(Marks.TYPE)) return;
        PacketDistributor.sendToPlayer(p, reader.read(p.server));
    }

    /** /replay caption some text: for scripts and operators. The line appears in everybody's replay at this moment. */
    private static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("replay").requires(s -> s.hasPermission(2)).then(Commands.literal("caption").then(
                Commands.argument("text", StringArgumentType.greedyString()).executes(c -> {
                    Line line = new Line(StringArgumentType.getString(c, "text"));
                    int n = 0;
                    for (ServerPlayer p : c.getSource().getServer().getPlayerList().getPlayers()) if (p.connection.hasChannel(Line.TYPE)) {
                        PacketDistributor.sendToPlayer(p, line);
                        n++;
                    }
                    c.getSource().sendSuccess(() -> Component.translatable("haldenreplay.command.caption"), false);
                    return n;
                }))));
    }
}
