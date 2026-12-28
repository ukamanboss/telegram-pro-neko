package tw.nekomimi.nekogram.settings;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildConfig;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Cells.SettingsSearchCell;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.ScaleStateListAnimator;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.LauncherIconController;
import org.telegram.ui.ProfileActivity.SearchAdapter.SearchResult;
import org.telegram.ui.ThemeActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import tw.nekomimi.nekogram.accessibility.AccessibilitySettingsActivity;
import tw.nekomimi.nekogram.helpers.CloudSettingsHelper;
import tw.nekomimi.nekogram.helpers.PasscodeHelper;
import tw.nekomimi.nekogram.helpers.remote.ConfigHelper;

public class NekoSettingsActivity extends BaseNekoSettingsActivity {

    private final List<ConfigHelper.News> newsList = new ArrayList<>();

    private final int generalRow = rowId++;
    private final int appearanceRow = rowId++;
    private final int animPresetRow = rowId++;
    private final int bgStyleRow = rowId++;
    private final int wallpaperRow = rowId++;
    private final int tgProUpdateRow = rowId++;
    private final int chatRow = rowId++;
    private final int passcodeRow = rowId++;
    private final int experimentRow = rowId++;
    private final int accessibilityRow = rowId++;

    private final int channelRow = rowId++;
    private final int websiteRow = rowId++;
    private final int sourceCodeRow = rowId++;
    private final int translationRow = rowId++;
    private final int donateRow = rowId++;

    private final int sponsorRow = 100;

    private final ArrayList<SearchResult> searchArray = createSearchArray();
    private final ArrayList<CharSequence> resultNames = new ArrayList<>();
    private final ArrayList<SearchResult> searchResults = new ArrayList<>();
    private boolean searchWas;
    private Runnable searchRunnable;
    private String lastSearchString;

    private FrameLayout topView;

    @Override
    public View createView(Context context) {
        if (parentLayout != null && parentLayout.isRightLayout()) {
            simpleActionBar.setBackButtonImage(R.drawable.ic_ab_close);
        }
        topView = new FrameLayout(context);

        // A restrained Obsidian hero surface keeps the settings landing page visually distinct
        // without changing Telegram's shared settings cells or their accessibility behavior.
        var heroCard = new FrameLayout(context);
        var heroBackground = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF20283A, 0xFF101521, 0xFF090C13}
        );
        heroBackground.setCornerRadius(AndroidUtilities.dp(24));
        heroBackground.setStroke(AndroidUtilities.dp(1), 0x45FFFFFF);
        heroCard.setBackground(heroBackground);
        topView.addView(heroCard, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, 188, Gravity.CENTER_HORIZONTAL | Gravity.TOP, 16, 8, 16, 0
        ));

        var logoContainer = new FrameLayout(context);
        var logoView = new ImageView(context);

        for (var icon : LauncherIconController.LauncherIcon.values()) {
            if (LauncherIconController.isEnabled(icon)) {
                logoView.setImageDrawable(new LauncherIconDrawable(context, icon));
                break;
            }
        }
        ScaleStateListAnimator.apply(logoContainer);
        logoContainer.setOnClickListener(v -> {
            presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
            AndroidUtilities.scrollToFragmentRow(getParentLayout(), "appIconSelectorRow");
        });
        logoContainer.addView(logoView, LayoutHelper.createFrame(68, 68, Gravity.CENTER_HORIZONTAL | Gravity.TOP, 0, 10, 0, 0));
        heroCard.addView(logoContainer, LayoutHelper.createFrame(92, 88, Gravity.CENTER_HORIZONTAL | Gravity.TOP, 0, 3, 0, 0));

        var titleView = new TextView(context);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22);
        titleView.setTypeface(AndroidUtilities.bold());
        titleView.setGravity(Gravity.CENTER);
        titleView.setSingleLine();
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleView.setText(LocaleController.getString(R.string.Nekogram));
        ThemeBind.textColor(titleView, Theme.key_windowBackgroundWhiteBlackText, resourcesProvider);
        heroCard.addView(titleView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL | Gravity.TOP, 12, 91, 12, 0));

        var subtitleView = new TextView(context);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        subtitleView.setGravity(Gravity.CENTER);
        subtitleView.setSingleLine();
        subtitleView.setEllipsize(TextUtils.TruncateAt.END);
        subtitleView.setText(String.format(Locale.US, "%s (%d)", BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE));
        ThemeBind.textColor(subtitleView, Theme.key_windowBackgroundWhiteGrayText, resourcesProvider);
        heroCard.addView(subtitleView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL | Gravity.TOP, 12, 121, 12, 0));

        var badgeView = new TextView(context);
        badgeView.setText("TG PRO  •  PERSONALIZE YOUR EXPERIENCE");
        badgeView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        badgeView.setTypeface(AndroidUtilities.bold());
        badgeView.setGravity(Gravity.CENTER);
        badgeView.setLetterSpacing(0.06f);
        badgeView.setTextColor(0xFFB9C8E8);
        heroCard.addView(badgeView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 22,
                Gravity.CENTER_HORIZONTAL | Gravity.TOP, 8, 151, 8, 0));

        var fragmentView = super.createView(context);

        var menu = simpleActionBar.createMenu();
        createSearchItem(menu, new ActionBarMenuItem.ActionBarMenuItemSearchListener() {

            @Override
            public void onSearchCollapse() {
                updateActionBarVisible();
                listView.adapter.update(true);
            }

            @Override
            public void onSearchExpand() {
                updateActionBarVisible();
                search("");
                listView.adapter.update(true);
            }

            @Override
            public void onTextChanged(EditText editText) {
                search(editText.getText().toString());
            }
        });
        var syncItem = menu.addItem(1, R.drawable.cloud_sync);
        syncItem.setContentDescription(LocaleController.getString(R.string.CloudConfig));
        CloudSettingsHelper.getInstance().addItems(this, syncItem);

        return fragmentView;
    }

    @Override
    protected boolean needActionBarPadding() {
        return false;
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (isSearchFieldVisible()) {
            items.add(UItem.asSpace(ActionBar.getCurrentActionBarHeight()));
            fillSearchItems(items);
            return;
        }

        items.add(UItem.asCustomShadow(topView, 204));

        items.add(UItem.asHeader("PERSONALIZATION"));
        items.add(UItem.asButtonSubtext(generalRow, R.drawable.msg_media,
                LocaleController.getString(R.string.General), "Language, network and app behavior").slug("general"));
        items.add(UItem.asButtonSubtext(appearanceRow, R.drawable.msg_theme,
                LocaleController.getString(R.string.ChangeChannelNameColor2), "Themes, icons, tabs and visual effects").slug("appearance"));
        String[] _animModes = new String[]{"Low-End (Lite Glass)", "Mid-Range (Balanced Glass)", "High-End (Ultra Liquid Glass)"};
        int _curAnim = org.telegram.messenger.LiteMode.getTgProAnimMode();
        if (_curAnim < 0 || _curAnim > 2) _curAnim = 2;
        items.add(UItem.asButtonSubtext(animPresetRow, R.drawable.msg_fave, "Device Animation Mode", _animModes[_curAnim]).slug("anim_preset"));
        String[] _bgStyles = new String[]{"Default Theme", "OLED Obsidian Glass", "Midnight Void Blue", "Deep Glass Slate"};
        int _curBg = org.telegram.messenger.MessagesController.getGlobalMainSettings().getInt("tgpro_bg_style", 1);
        if (_curBg < 0 || _curBg > 3) _curBg = 1;
        items.add(UItem.asButtonSubtext(bgStyleRow, R.drawable.msg_theme, "App Background Style", _bgStyles[_curBg]).slug("bg_style"));
        items.add(UItem.asButtonSubtext(wallpaperRow, R.drawable.msg_photos,
                "Custom Chat Wallpaper", "Choose a photo or gradient").slug("chat_wallpaper"));

        items.add(UItem.asShadow(null));
        items.add(UItem.asHeader("CHAT & SECURITY"));
        items.add(UItem.asButtonSubtext(chatRow, R.drawable.msg_discussion,
                LocaleController.getString(R.string.Chat), "Messages, gestures and media").slug("chat"));
        if (!PasscodeHelper.isSettingsHidden()) {
            items.add(UItem.asButton(passcodeRow, R.drawable.msg_secret, LocaleController.getString(R.string.PasscodeNeko)).slug("passcode"));
        }
        items.add(UItem.asButtonSubtext(experimentRow, R.drawable.msg_fave,
                LocaleController.getString(R.string.NotificationsOther), "Optional and experimental controls").slug("experiment"));
        if (BuildConfig.DEBUG || AndroidUtilities.isAccessibilityTouchExplorationEnabled()) {
            items.add(UItem.asButton(accessibilityRow, LocaleController.getString(R.string.AccessibilitySettings)).slug("accessibility"));
        }
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("UPDATES & COMMUNITY"));
        items.add(UItem.asButtonSubtext(tgProUpdateRow, R.drawable.msg_download,
                "Check for Updates", "Installed build #" + tw.nekomimi.nekogram.TgProUpdater.BUILD_NUMBER + " • Tap to check").slug("tgpro_update"));
        items.add(UItem.asButtonSubtext(channelRow, R.drawable.msg_channel,
                "Developer", "UK AMAN BOSS (@ukamanbossofficial)").slug("channel"));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        if (item.instanceOf(SettingsSearchCell.Factory.class)) {
            if (item.object instanceof SearchResult r) {
                r.open(null);
            }
            return;
        }
        var id = item.id;
        if (id == chatRow) {
            presentFragment(new NekoChatSettingsActivity());
        } else if (id == generalRow) {
            presentFragment(new NekoGeneralSettingsActivity());
        } else if (id == animPresetRow) {
            String[] _modes = new String[]{"Low-End (Lite Glass)", "Mid-Range (Balanced Glass)", "High-End (Ultra Liquid Glass)"};
            new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity())
                    .setTitle("Device Animation Mode")
                    .setItems(_modes, (dialog, which) -> {
                        org.telegram.messenger.MessagesController.getGlobalMainSettings().edit().putInt("tgpro_anim_mode", which).apply();
                        if (listView != null && listView.adapter != null) { listView.adapter.update(true); }
                        if (parentLayout != null) {
                            org.telegram.messenger.NotificationCenter.getGlobalInstance().postNotificationName(org.telegram.messenger.NotificationCenter.didSetNewTheme, false); parentLayout.rebuildAllFragmentViews(false, false);
                        }
                        android.widget.Toast.makeText(getParentActivity(), "Mode: " + _modes[which], android.widget.Toast.LENGTH_SHORT).show();
                    })
                    .show();
        } else if (id == bgStyleRow) {
            String[] _bgs = new String[]{"Default Theme", "OLED Obsidian Glass", "Midnight Void Blue", "Deep Glass Slate"};
            new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity())
                    .setTitle("App Background Style")
                    .setItems(_bgs, (dialog, which) -> {
                        org.telegram.messenger.MessagesController.getGlobalMainSettings().edit().putInt("tgpro_bg_style", which).apply();
                        if (listView != null && listView.adapter != null) { listView.adapter.update(true); }
                        if (parentLayout != null) { org.telegram.messenger.NotificationCenter.getGlobalInstance().postNotificationName(org.telegram.messenger.NotificationCenter.didSetNewTheme, false); parentLayout.rebuildAllFragmentViews(false, false); }
                        android.widget.Toast.makeText(getParentActivity(), "Background: " + _bgs[which], android.widget.Toast.LENGTH_SHORT).show();
                    })
                    .show();
        } else if (id == tgProUpdateRow) {
            tw.nekomimi.nekogram.TgProUpdater.check(getParentActivity(), true);
        } else if (id == wallpaperRow) {
            presentFragment(new org.telegram.ui.WallpapersListActivity(0));
        } else if (id == appearanceRow) {
            presentFragment(new NekoAppearanceSettingsActivity());
        } else if (id == passcodeRow) {
            presentFragment(new NekoPasscodeSettingsActivity());
        } else if (id == experimentRow) {
            presentFragment(new NekoExperimentalSettingsActivity());
        } else if (id == accessibilityRow) {
            presentFragment(new AccessibilitySettingsActivity());
        } else if (id == channelRow) {
            getMessagesController().openByUserName("ukamanbossofficial", this, 1);
        } else if (id == donateRow) {
            presentFragment(new NekoDonateActivity());
        } else if (id == translationRow) {
            Browser.openUrl(getParentActivity(), "https://github.com/ukamanboss/telegram-pro-neko/releases/latest");
        } else if (id == websiteRow) {
            Browser.openUrl(getParentActivity(), "https://github.com/ukamanboss/telegram-pro-neko/releases/latest");
        } else if (id == sourceCodeRow) {
            Browser.openUrl(getParentActivity(), "https://github.com/ukamanboss/telegram-pro-neko/releases/latest");
        } else if (id >= sponsorRow) {
            var news = newsList.get(id - sponsorRow);
            Browser.openUrl(getParentActivity(), news.url);
        }
    }

    @Override
    protected boolean onItemLongClick(UItem item, View view, int position, float x, float y) {
        var id = item.id;
        if (id >= sponsorRow) {
            var news = newsList.get(id - sponsorRow);
            if (news.id != null) {
                ItemOptions.makeOptions(this, view)
                        .setScrimViewBackground(listView.getClipBackground(view))
                        .add(R.drawable.msg_cancel, LocaleController.getString(R.string.Hide), () -> {
                            ConfigHelper.removeNews(news.id);
                            listView.adapter.update(true);
                        })
                        .setMinWidth(190)
                        .show();
                return true;
            }
        }
        return super.onItemLongClick(item, view, position, x, y);
    }

    @Override
    protected String getActionBarTitle() {
        return LocaleController.getString(R.string.NekoSettings);
    }

    @Override
    protected String getKey() {
        return "";
    }

    private static BaseNekoSettingsActivity createFragment(int icon) {
        if (icon == R.drawable.msg_media) {
            return new NekoGeneralSettingsActivity();
        } else if (icon == R.drawable.msg_theme) {
            return new NekoAppearanceSettingsActivity();
        } else if (icon == R.drawable.msg_discussion) {
            return new NekoChatSettingsActivity();
        } else if (icon == R.drawable.msg_fave) {
            return new NekoExperimentalSettingsActivity();
        }
        return new NekoSettingsActivity();
    }

    private ArrayList<SearchResult> createSearchArray() {
        var searchResultList = new ArrayList<SearchResult>();
        var icons = new int[]{
                R.drawable.msg_media,
                R.drawable.msg_theme,
                R.drawable.msg_discussion,
                R.drawable.msg_fave,
        };
        for (var i = 0; i < icons.length; i++) {
            var icon = icons[i];
            var fragment = createFragment(icon);
            var items = new ArrayList<UItem>();
            fragment.fillItems(items, null);
            var fragmentTitle = fragment.getActionBarTitle();
            String headerText = null;
            for (var item : items) {
                if (item.viewType == UniversalAdapter.VIEW_TYPE_HEADER) {
                    headerText = item.text.toString();
                    continue;
                } else if (item.viewType == UniversalAdapter.VIEW_TYPE_SHADOW) {
                    headerText = null;
                    continue;
                }
                if (TextUtils.isEmpty(item.slug)) continue;
                searchResultList.add(new SearchResult(i * 1000 + item.id, item.text.toString(), null, fragmentTitle, fragmentTitle.equals(headerText) ? null : headerText, icon, () -> {
                    var fragment1 = createFragment(icon);
                    presentFragment(fragment1);
                    fragment1.scrollToRow(item.slug, null);
                }));
            }
            searchResultList.add(new SearchResult(10000 + i, fragmentTitle, icon, () -> presentFragment(fragment)));
        }
        searchResultList.add(new SearchResult(8000, LocaleController.getString(R.string.EmojiUseDefault), null, LocaleController.getString(R.string.Chat), LocaleController.getString(R.string.EmojiSets), R.drawable.msg_theme, () -> {
            var fragment = new NekoEmojiSettingsActivity();
            presentFragment(fragment);
            fragment.scrollToRow("useSystemEmoji", null);
        }));

        searchResultList.add(new SearchResult(20000, LocaleController.getString(R.string.OfficialChannel), "@" + LocaleController.getString(R.string.OfficialChannelUsername), R.drawable.msg2_help, () -> getMessagesController().openByUserName(LocaleController.getString(R.string.OfficialChannelUsername), this, 1)));
        searchResultList.add(new SearchResult(20004, LocaleController.getString(R.string.Donate), LocaleController.getString(R.string.DonateAbout), R.drawable.msg2_help, () -> presentFragment(new NekoDonateActivity())));

        return searchResultList;
    }

    private void fillSearchItems(ArrayList<UItem> items) {
        if (searchWas) {
            for (int i = 0; i < searchResults.size(); i++) {
                items.add(SettingsSearchCell.Factory.of(resultNames.get(i), searchResults.get(i)));
            }
            if (!searchResults.isEmpty()) items.add(UItem.asShadow(null));
        }
    }

    private void search(String text) {
        lastSearchString = text;
        if (searchRunnable != null) {
            Utilities.searchQueue.cancelRunnable(searchRunnable);
            searchRunnable = null;
        }
        if (TextUtils.isEmpty(text)) {
            searchWas = false;
            searchResults.clear();
            resultNames.clear();
            listView.adapter.update(true);
            return;
        }
        Utilities.searchQueue.postRunnable(searchRunnable = () -> {
            var results = new ArrayList<SearchResult>();
            var names = new ArrayList<CharSequence>();
            var lowerQuery = text.toLowerCase();
            for (var result : searchArray) {
                var title = result.searchTitle.toLowerCase();
                var index = title.indexOf(lowerQuery);
                var matchLen = lowerQuery.length();
                if (index < 0) continue;
                var ssb = new SpannableStringBuilder(result.searchTitle);
                ssb.setSpan(new ForegroundColorSpan(getThemedColor(Theme.key_windowBackgroundWhiteBlueText4)), index, Math.min(index + matchLen, ssb.length()), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                results.add(result);
                names.add(ssb);
            }

            AndroidUtilities.runOnUIThread(() -> {
                if (!text.equals(lastSearchString)) {
                    return;
                }
                searchWas = true;
                searchResults.clear();
                resultNames.clear();
                searchResults.addAll(results);
                resultNames.addAll(names);
                listView.adapter.update(true);
            });
        }, 300);
    }
}
