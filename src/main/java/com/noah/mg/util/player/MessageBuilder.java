package com.noah.mg.util.player;

import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MessageBuilder {

    public static MessageBuilder of(String text) {
        return new MessageBuilder(text);
    }

    public static MessageBuilder of() {
        return MessageBuilder.of("");
    }

    private BaseComponent head;
    private BaseComponent current;

    private MessageBuilder(String text) {
        this.head = new TextComponent(text);
        this.current = this.head;
    }

    public MessageBuilder hover(String... text) {
        return this.hover(Arrays.asList(text));
    }

    public MessageBuilder hover(List<String> text) {
        this.current.setHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                text.stream()
                        .map(Text::new)
                        .collect(Collectors.toList())
        ));
        return this;
    }

    public MessageBuilder add(String text) {
        this.current = new TextComponent(text);
        this.head.addExtra(this.current);
        return this;
    }

    public BaseComponent build() {
        this.current = null;
        return this.head;
    }


}
