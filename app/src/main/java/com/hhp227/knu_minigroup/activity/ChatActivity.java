package com.hhp227.knu_minigroup.activity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AbsListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.hhp227.knu_minigroup.adapter.MessageListAdapter;
import com.hhp227.knu_minigroup.databinding.ActivityChatBinding;
import com.hhp227.knu_minigroup.dto.MessageItem;
import com.hhp227.knu_minigroup.helper.NotificationHelper;
import com.hhp227.knu_minigroup.helper.ReportHelper;
import com.hhp227.knu_minigroup.viewmodel.ChatViewModel;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {
    private static final int JUMP_TO_BOTTOM_ITEM_THRESHOLD = 4;

    private static final int SMOOTH_SCROLL_ITEM_COUNT = 20;

    private int mCurrentScrollState;

    private boolean mHasSelection;

    private boolean mIsJumpToBottomVisible;

    private ActivityChatBinding mBinding;

    private MessageListAdapter mAdapter;

    private ChatViewModel mViewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mBinding = ActivityChatBinding.inflate(getLayoutInflater());
        mViewModel = new ViewModelProvider(this).get(ChatViewModel.class);
        mAdapter = new MessageListAdapter(new ArrayList<MessageItem>(), mViewModel.getUser().getUid());

        setContentView(mBinding.getRoot());
        setSupportActionBar(mBinding.toolbar);
        if (getSupportActionBar() != null) {
            boolean isGroupChat = getIntent().getBooleanExtra("grp_chat", false);

            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getIntent().getStringExtra("chat_nm") + (isGroupChat ? " 그룹채팅방" : ""));
        }
        subscribeUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // 처음 불러오기에 실패했다면 화면에 돌아올 때 다시 시도한다
        mViewModel.fetchInitialPage();
        mViewModel.keepNotificationAsRead();
        mViewModel.resumeReading();
        NotificationHelper.enterChatRoom(this, getIntent().getStringExtra("uid"));
    }

    @Override
    protected void onStop() {
        super.onStop();
        mViewModel.removeNotificationObserver();
        mViewModel.pauseReading();
        NotificationHelper.leaveChatRoom(getIntent().getStringExtra("uid"));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mBinding = null;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(Menu.NONE, 1, Menu.NONE, "신고하기");
        // 그룹 채팅방은 그룹을 탈퇴하면 목록에서 빠지므로 1:1 채팅방에만 둔다
        if (!getIntent().getBooleanExtra("grp_chat", false)) {
            menu.add(Menu.NONE, 2, Menu.NONE, "채팅방 나가기");
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        } else if (item.getItemId() == 1) {
            boolean isGroupChat = getIntent().getBooleanExtra("grp_chat", false);

            ReportHelper.report(this, "채팅방", (isGroupChat ? "그룹 채팅방: " : "1:1 채팅 상대: ") + getIntent().getStringExtra("chat_nm") + " (" + getIntent().getStringExtra("uid") + ")\n"
                    + "신고자: " + mViewModel.getUser().getUid() + "\n"
                    + "문제가 된 메시지의 내용과 보낸 시각을 사유에 함께 적어 주세요.\n");
            return true;
        } else if (item.getItemId() == 2) {
            showLeaveDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showLeaveDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle("채팅방 나가기");
        builder.setMessage("채팅방을 나가면 내 대화 내용이 모두 삭제되고 되돌릴 수 없습니다. 상대방의 대화 내용은 그대로 남습니다.");
        builder.setPositiveButton("나가기", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mViewModel.leaveChatRoom();
            }
        });
        builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private void subscribeUi() {
        mBinding.setViewModel(mViewModel);
        mBinding.setLifecycleOwner(this);
        mBinding.lvMessage.setAdapter(mAdapter);
        mBinding.tvJumpToBottom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                jumpToBottom();
            }
        });
        mBinding.etInputMsg.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    mBinding.lvMessage.setTranscriptMode(AbsListView.TRANSCRIPT_MODE_NORMAL);
                }
            }
        });
        mBinding.lvMessage.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                mCurrentScrollState = scrollState;
            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                mHasSelection = firstVisibleItem + visibleItemCount > totalItemCount - 20;
                int lastVisibleItem = firstVisibleItem + visibleItemCount - 1;
                // ListView는 남은 스크롤 거리를 알려주지 않아 보이는 메시지의 평균 높이로 추정한다
                int remainingHeight = visibleItemCount == 0 ? 0
                        : view.getHeight() / visibleItemCount * (totalItemCount - 1 - lastVisibleItem);

                updateJumpToBottomButton(lastVisibleItem, totalItemCount, remainingHeight);
                if (firstVisibleItem == 0 && mCurrentScrollState != SCROLL_STATE_IDLE) {
                    mViewModel.fetchPreviousPage();
                }
            }
        });
        mViewModel.getMessageItemList().observe(this, new Observer<List<MessageItem>>() {
            @Override
            public void onChanged(List<MessageItem> messageItems) {
                mAdapter.submitList(messageItems);
            }
        });
        mViewModel.getScrollEvent().observe(this, new Observer<ChatViewModel.ScrollEvent>() {
            @Override
            public void onChanged(ChatViewModel.ScrollEvent scrollEvent) {
                if (scrollEvent != null && scrollEvent.received) {
                    // 지난 메시지를 읽는 중(버튼이 떠 있을 때)이면 읽던 위치를 유지한다
                    if (!mIsJumpToBottomVisible) {
                        mBinding.lvMessage.setSelection(scrollEvent.itemCount - 1);
                    }
                    return;
                }
                if (scrollEvent == null || (!scrollEvent.initialLoad && !mHasSelection && !scrollEvent.requestedMore)) {
                    return;
                }
                try {
                    mBinding.lvMessage.setSelection(scrollEvent.initialLoad ? scrollEvent.itemCount : scrollEvent.addedCount);
                } catch (Exception ignored) {
                }
            }
        });
        mViewModel.isLeft().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isLeft) {
                if (isLeft) {
                    finish();
                }
            }
        });
        mViewModel.getMessageFormState().observe(this, new Observer<ChatViewModel.InputMessageFormState>() {
            @Override
            public void onChanged(ChatViewModel.InputMessageFormState inputMessageFormState) {
                if (inputMessageFormState != null && inputMessageFormState.messageError != null) {
                    Toast.makeText(ChatActivity.this, inputMessageFormState.messageError, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // 최신 메시지에서 멀어졌을 때만 버튼을 보인다 — 아래에 메시지가 5개 이상 남았거나 화면 높이보다 더 올라간 경우
    private void updateJumpToBottomButton(int lastVisibleItem, int itemCount, int remainingHeight) {
        if (mBinding != null) {
            int itemsBelow = itemCount - 1 - lastVisibleItem;
            boolean isVisible = lastVisibleItem >= 0 && itemsBelow > 0
                    && (itemsBelow > JUMP_TO_BOTTOM_ITEM_THRESHOLD || remainingHeight > mBinding.lvMessage.getHeight());

            if (mIsJumpToBottomVisible != isVisible) {
                mIsJumpToBottomVisible = isVisible;
                View button = mBinding.tvJumpToBottom;
                float hiddenOffset = 32 * getResources().getDisplayMetrics().density;

                button.animate().cancel();
                if (isVisible) {
                    if (button.getVisibility() != View.VISIBLE) {
                        button.setAlpha(0f);
                        button.setTranslationY(hiddenOffset);
                        button.setVisibility(View.VISIBLE);
                    }
                    button.animate().alpha(1f).translationY(0f);
                } else {
                    button.animate().alpha(0f).translationY(hiddenOffset).withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            button.setVisibility(View.INVISIBLE);
                        }
                    });
                }
            }
        }
    }

    // 멀리 있으면 마지막 근처까지 먼저 건너뛴 뒤 부드럽게 내려간다
    private void jumpToBottom() {
        int lastPosition = mAdapter.getCount() - 1;

        if (lastPosition < 0) {
            return;
        }
        if (lastPosition - mBinding.lvMessage.getLastVisiblePosition() > SMOOTH_SCROLL_ITEM_COUNT) {
            mBinding.lvMessage.setSelection(lastPosition - SMOOTH_SCROLL_ITEM_COUNT);
        }
        mBinding.lvMessage.post(new Runnable() {
            @Override
            public void run() {
                if (mBinding != null) {
                    mBinding.lvMessage.smoothScrollToPosition(lastPosition);
                }
            }
        });
    }
}
