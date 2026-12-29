package com.hhp227.knu_minigroup.handler;

public interface OnActivityChatEventListener {
    void onSelectEmojiClick();

    void onAttachFileClick();

    void onSelectImageClick();

    void onInputClick();

    void onInputFocusChange(boolean hasFocus);

    void onJumpToBottomClick();
}
