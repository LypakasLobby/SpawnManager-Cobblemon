package com.lypaka.spawnmanager.Handlers;

import com.cobblemon.mod.common.api.dialogue.*;
import com.cobblemon.mod.common.api.dialogue.input.DialogueOption;
import com.cobblemon.mod.common.api.dialogue.input.DialogueOptionSetInput;
import kotlin.Unit;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Map;

public class SpawnDialogueHandler {

    public static boolean hasDialogue (ServerPlayerEntity player) {

        return DialogueManager.INSTANCE.getActiveDialogues().containsKey(player.getUuid());

    }

    public static void confirm (ServerPlayerEntity player, List<String> lines, String yes, String no, Runnable onConfirm) {

        if (hasDialogue(player)) return;

        DialogueOption confirm = createOption("yes", yes, onConfirm);
        DialogueOption cancel = createOption("no", no, () -> {});

        open(player, lines, List.of(confirm, cancel));

    }

    public static void message (ServerPlayerEntity player, List<String> lines, String button, Runnable onContinue) {

        if (hasDialogue(player)) return;

        DialogueOption option = createOption("continue", button, onContinue);

        open(player, lines, List.of(option));

    }

    private static DialogueOption createOption (String value, String text, Runnable action) {

        return new DialogueOption(
                new WrappedDialogueText(Text.literal(text)),
                value,
                new FunctionDialogueAction((dialogue, input) -> {

                    if (!dialogue.isActive()) return Unit.INSTANCE;

                    dialogue.close();
                    action.run();

                    return Unit.INSTANCE;

                }),
                new FunctionDialoguePredicate(dialogue -> true),
                new FunctionDialoguePredicate(dialogue -> true)
        );

    }

    private static void open (ServerPlayerEntity player, List<String> lines, List<DialogueOption> options) {

        DialoguePage page = new DialoguePage();

        page.setId("spawn_dialogue");

        page.setLines(
                lines.stream()
                        .map(line -> (DialogueText) new WrappedDialogueText(Text.literal(line)))
                        .toList()
        );

        DialogueOptionSetInput input = new DialogueOptionSetInput();

        input.setOptions(options);
        input.setVertical(true);

        page.setInput(input);

        Dialogue dialogue = new Dialogue(
                List.of(page),
                Dialogue.Companion.getDEFAULT_BACKGROUND(),
                new FunctionDialogueAction((active, value) -> {

                    active.close();

                    return Unit.INSTANCE;

                }),
                Map.of(),
                new FunctionDialogueAction((active, value) -> Unit.INSTANCE)
        );

        DialogueManager.startDialogue(player, dialogue);

    }

}
