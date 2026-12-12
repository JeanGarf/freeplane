package org.freeplane.main.application;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public class FolderOpenCommandTest {

    @Test
    public void isNotDefinedWhenTemplateIsNullEmptyOrBlank() {
        assertThat(new FolderOpenCommand(null).isDefined()).isFalse();
        assertThat(new FolderOpenCommand("").isDefined()).isFalse();
        assertThat(new FolderOpenCommand("   ").isDefined()).isFalse();
    }

    @Test
    public void isDefinedWhenTemplateHasContent() {
        assertThat(new FolderOpenCommand("nautilus {path}").isDefined()).isTrue();
    }

    @Test
    public void replacesPlaceholderInSimpleCommand() {
        assertThat(new FolderOpenCommand("nautilus {path}").commandFor("/home/user/docs"))
            .containsExactly("nautilus", "/home/user/docs");
    }

    @Test
    public void keepsFolderPathWithSpacesAsSingleArgument() {
        assertThat(new FolderOpenCommand("nautilus \"{path}\"").commandFor("/home/user/my docs"))
            .containsExactly("nautilus", "/home/user/my docs");
    }

    @Test
    public void keepsQuotedExecutablePathWithSpacesAsSingleArgument() {
        assertThat(new FolderOpenCommand("\"C:\\Program Files\\tc\\TOTALCMD64.EXE\" /O /T \"{path}\"")
            .commandFor("C:\\My Docs"))
            .containsExactly("C:\\Program Files\\tc\\TOTALCMD64.EXE", "/O", "/T", "C:\\My Docs");
    }

    @Test
    public void replacesPlaceholderInsideLargerArgument() {
        assertThat(new FolderOpenCommand("explorer.exe /select,\"{path}\"").commandFor("C:\\a b"))
            .containsExactly("explorer.exe", "/select,C:\\a b");
    }

    @Test
    public void ignoresRepeatedWhitespaceBetweenArguments() {
        assertThat(new FolderOpenCommand("  dolphin    {path}  ").commandFor("/x"))
            .containsExactly("dolphin", "/x");
    }
}
