package dev.markuser;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class MarkUser implements ClientModInitializer {
    // Spielername (klein geschrieben) -> Text
    public static final Map<String, String> MARKS = new HashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("markuser.json");

    @Override
    public void onInitializeClient() {
        load();

        SuggestionProvider<FabricClientCommandSource> online = (ctx, builder) ->
                SharedSuggestionProvider.suggest(
                        ctx.getSource().getClient().getConnection().getOnlinePlayers().stream()
                                .map(info -> info.getProfile().name()), builder);

        SuggestionProvider<FabricClientCommandSource> marked = (ctx, builder) ->
                SharedSuggestionProvider.suggest(MARKS.keySet(), builder);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            dispatcher.register(literal("markusername")
                    .then(argument("user", StringArgumentType.word()).suggests(online)
                            .then(argument("text", StringArgumentType.greedyString())
                                    .executes(ctx -> {
                                        String user = StringArgumentType.getString(ctx, "user");
                                        String text = StringArgumentType.getString(ctx, "text");
                                        MARKS.put(user.toLowerCase(Locale.ROOT), text);
                                        save();
                                        ctx.getSource().sendFeedback(Component.literal(user + " markiert: " + text));
                                        return 1;
                                    }))));

            dispatcher.register(literal("unmarkuser")
                    .then(argument("user", StringArgumentType.word()).suggests(marked)
                            .executes(ctx -> {
                                String user = StringArgumentType.getString(ctx, "user");
                                boolean removed = MARKS.remove(user.toLowerCase(Locale.ROOT)) != null;
                                save();
                                ctx.getSource().sendFeedback(Component.literal(removed
                                        ? "Markierung von " + user + " entfernt."
                                        : user + " war nicht markiert."));
                                return 1;
                            })));
        });
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Map<String, String> data = new Gson().fromJson(Files.readString(FILE),
                    new TypeToken<Map<String, String>>() {}.getType());
            if (data != null) MARKS.putAll(data);
        } catch (Exception e) {
            System.err.println("[MarkUser] Laden fehlgeschlagen: " + e);
        }
    }

    private static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(MARKS));
        } catch (IOException e) {
            System.err.println("[MarkUser] Speichern fehlgeschlagen: " + e);
        }
    }
}
