package com.example.finefilterview;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetBehavior;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 精细筛选自定义View（新手友好版）
 * 功能：
 * 1. 点击触发按钮弹出BottomSheet筛选框
 * 2. 支持多分组单选筛选
 * 3. 显示已选数量Badge
 * 4. 点击确定回调筛选结果，点击其他关闭方式不修改筛选状态
 * 5. 所有外观可配置
 * 6. 修复滑动冲突：分类多时内容可正常滚动
 * 7. 修复打开对话框闪烁（第一次及后续均生效）
 * 8. 修复选项少时弹窗不在底部的问题
 */

/**
 * 精细筛选自定义View（修复颜色冲突版，新手友好）
 * 所有颜色都在res/values/colors.xml里管理，不会出现字和背景同色的问题
 */
public class FineFilterView extends FrameLayout {

    // ======================== 对外API文档 ========================
    /**
     * 以下是对外可调用的方法列表，按功能分组：
     *
     * 【数据设置】
     * - setFilterGroups(List<FilterGroup> groups): 设置筛选分组数据（必须先调用）
     * - addFilterGroupFromMap(String groupKey, String title, Map<String, String> optionsMap): 通过Map添加单个筛选分组
     * - addFilterGroupsFromMaps(List<String> groupKeys, List<String> titles, List<Map<String, String>> optionsMaps): 通过多个Map批量添加筛选分组
     *
     * 【回调监听】
     * - setOnFilterConfirmListener(OnFilterConfirmListener listener): 设置确定按钮回调
     * - setOnFilterResetListener(OnFilterResetListener listener): 设置重置按钮回调
     * - setOnFilterDismissListener(OnFilterDismissListener listener): 设置筛选框关闭回调
     *
     * 【外观配置 - 确定按钮】
     * - setConfirmButtonBgColor(@ColorRes int colorRes): 设置确定按钮背景色
     * - setConfirmButtonTextColor(@ColorRes int colorRes): 设置确定按钮文字颜色
     * - setConfirmButtonCornerRadius(float radiusDp): 设置确定按钮圆角
     *
     * 【外观配置 - 重置按钮】
     * - setResetButtonBgColor(@ColorRes int colorRes): 设置重置按钮背景色
     * - setResetButtonTextColor(@ColorRes int colorRes): 设置重置按钮文字颜色
     * - setResetButtonCornerRadius(float radiusDp): 设置重置按钮圆角
     *
     * 【外观配置 - 关闭按钮】
     * - setCloseIconColor(@ColorRes int colorRes): 设置关闭按钮图标颜色
     * - setCloseIconSize(float sizeDp): 设置关闭按钮图标大小
     * - setCloseIconRes(@DrawableRes int iconRes): 设置关闭按钮图标资源
     *
     * 【外观配置 - 触发按钮（"精细筛选"按钮）】
     * - setTriggerText(String text): 设置触发按钮文案
     * - setTriggerTextColor(@ColorRes int colorRes): 设置触发按钮文字颜色
     * - setTriggerTextSize(float textSizeSp): 设置触发按钮文字大小
     * - setTriggerBgColor(@ColorRes int colorRes): 设置触发按钮背景色
     * - setTriggerCornerRadius(float radiusDp): 设置触发按钮圆角
     * - setAutoAdjustHeight(boolean autoAdjust): 设置是否自动调整高度以适应文字
     * - setFixedHeight(float heightDp): 设置固定高度（当autoAdjustHeight=false时生效）
     * - setTriggerStyle(String text, @ColorRes int textColorRes, float textSizeSp,
     *                   @ColorRes int bgColorRes, float cornerRadiusDp, boolean autoAdjustHeight):
     *                   一次性设置触发按钮多个样式属性
     *
     * 【外观配置 - 角标（Badge）】
     * - setBadgeBackgroundColor(@ColorRes int colorRes): 设置角标背景色
     * - setBadgeTextColor(@ColorRes int colorRes): 设置角标文字颜色
     *
     * 【交互控制】
     * - showFilterSheet(): 显示筛选弹窗
     * - dismissFilterSheet(): 关闭筛选弹窗
     * - resetAll(): 重置所有筛选状态
     * - destroy(): 销毁资源，避免内存泄漏
     *
     * 【状态获取】
     * - getSelectedCount(): 获取当前已选筛选数量
     */

    // ======================== 数据模型（不用改） ========================
    public static class FilterOption {
        public final String label;
        public final String value;
        public FilterOption(String label, String value) {
            this.label = label;
            this.value = value;
        }
    }

    public static class FilterGroup {
        public final String groupKey;
        public final String title;
        public final List<FilterOption> options;
        public FilterGroup(String groupKey, String title, List<FilterOption> options) {
            this.groupKey = groupKey;
            this.title = title;
            this.options = options != null ? options : new ArrayList<>();
        }
    }

    // ======================== 回调接口（不用改） ========================
    public interface OnFilterConfirmListener {
        void onConfirm(@NonNull List<String> selectedValues, @NonNull Map<String, String> selectedMap);
    }

    public interface OnFilterResetListener {
        void onReset();
    }

    public interface OnFilterDismissListener {
        void onDismiss();
    }

    // ======================== 成员变量 ========================
    // 视图
    private TextView tvTrigger;
    private TextView tvBadge;
    private BottomSheetDialog sheetDialog;
    private LinearLayout containerFilters;
    private TextView tvConfirm;
    private TextView tvReset;
    private ImageView ivClose;
    private NestedScrollView nestedScrollView;
    private View bottomButtonsContainer; // 底部按钮容器

    // 筛选数据
    private List<FilterGroup> filterGroups = new ArrayList<>();
    private Map<String, Integer> tempSelectedIndices = new HashMap<>();
    private Map<String, Integer> officialSelectedIndices = new HashMap<>();

    // 回调
    private OnFilterConfirmListener confirmListener;
    private OnFilterResetListener resetListener;
    private OnFilterDismissListener dismissListener;

    // 外观配置（默认值，现在从资源读，不用硬编码）
    private int confirmBgColorRes = R.color.filter_btn_confirm_bg;
    private int confirmTextColorRes = R.color.filter_text_white;
    private float confirmCornerRadius = dp2px(8);
    private int resetBgColorRes = R.color.filter_btn_reset_bg;
    private int resetTextColorRes = R.color.filter_text_primary;
    private float resetCornerRadius = dp2px(8);
    private int closeIconColorRes = R.color.filter_close_icon;
    private int closeIconSize = dp2px(24);
    @DrawableRes private int closeIconRes = R.drawable.ic_close;

    // 触发按钮的样式配置
    private String triggerText = "精细筛选"; // 默认文案
    private int triggerTextColorRes = R.color.filter_text_primary; // 默认深灰文字
    private int triggerBgColorRes = R.color.filter_btn_confirm_bg; // 默认背景
    private float triggerTextSizeSp = 15f; // 默认文字大小（单位sp）
    private float triggerCornerRadiusDp = 18f; // 默认圆角
    private boolean autoAdjustHeight = true; // 是否自动调整高度
    private float fixedHeightDp = 36f; // 固定高度（当autoAdjustHeight=false时使用）

    // 角标背景色（默认红色）
    private int badgeBgColorRes = R.color.filter_badge_bg;

    // 弹性动画参数
    private float bounceStiffness = 400f;
    private float bounceDampingRatio = 0.55f;

    // BottomSheet配置
    private int peekHeightPercent = 75; // 半展开高度百分比（默认75%屏幕高度）
    private boolean fitToContents = false; // 是否适应内容高度（false表示允许全屏展开）
    private boolean skipCollapsed = false; // 是否跳过半展开状态（false表示下滑先回到半展开）
    private boolean hideable = true; // 是否允许下滑关闭（true表示允许下滑关闭）

    // 保存 BottomSheetBehavior 引用
    private BottomSheetBehavior<FrameLayout> bottomSheetBehavior;

    // ======================== 构造方法（不用改） ========================
    public FineFilterView(Context context) {
        super(context);
        init(null);
    }

    public FineFilterView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }

    private void init(@Nullable AttributeSet attrs) {
        // 加载触发按钮布局
        LayoutInflater.from(getContext()).inflate(R.layout.layout_view_fine_filter, this, true);
        tvTrigger = findViewById(R.id.tv_trigger);
        tvBadge = findViewById(R.id.tv_badge);

        // 读取自定义属性（如果有）
        if (attrs != null) {
            TypedArray ta = getContext().obtainStyledAttributes(attrs, R.styleable.FineFilterView);
            try {
                // 触发按钮
                if (ta.hasValue(R.styleable.FineFilterView_ffv_triggerText)) {
                    triggerText = ta.getString(R.styleable.FineFilterView_ffv_triggerText);
                }
                if (ta.hasValue(R.styleable.FineFilterView_ffv_triggerTextColor)) {
                    triggerTextColorRes = ta.getResourceId(R.styleable.FineFilterView_ffv_triggerTextColor, triggerTextColorRes);
                }
                if (ta.hasValue(R.styleable.FineFilterView_ffv_triggerTextSize)) {
                    triggerTextSizeSp = px2sp(ta.getDimensionPixelSize(R.styleable.FineFilterView_ffv_triggerTextSize,
                            (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, triggerTextSizeSp, getResources().getDisplayMetrics())));
                }
                if (ta.hasValue(R.styleable.FineFilterView_ffv_triggerBgColor)) {
                    triggerBgColorRes = ta.getResourceId(R.styleable.FineFilterView_ffv_triggerBgColor, triggerBgColorRes);
                }
                if (ta.hasValue(R.styleable.FineFilterView_ffv_triggerCornerRadius)) {
                    triggerCornerRadiusDp = px2dp(ta.getDimensionPixelSize(R.styleable.FineFilterView_ffv_triggerCornerRadius,
                            (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, triggerCornerRadiusDp, getResources().getDisplayMetrics())));
                }
                if (ta.hasValue(R.styleable.FineFilterView_ffv_autoAdjustHeight)) {
                    autoAdjustHeight = ta.getBoolean(R.styleable.FineFilterView_ffv_autoAdjustHeight, autoAdjustHeight);
                }
                if (ta.hasValue(R.styleable.FineFilterView_ffv_fixedHeight)) {
                    fixedHeightDp = px2dp(ta.getDimensionPixelSize(R.styleable.FineFilterView_ffv_fixedHeight,
                            dp2px(fixedHeightDp)));
                    autoAdjustHeight = false;
                }

                // 确定按钮
                if (ta.hasValue(R.styleable.FineFilterView_ffv_confirmBgColor)) {
                    confirmBgColorRes = ta.getResourceId(R.styleable.FineFilterView_ffv_confirmBgColor, confirmBgColorRes);
                }
                if (ta.hasValue(R.styleable.FineFilterView_ffv_confirmTextColor)) {
                    confirmTextColorRes = ta.getResourceId(R.styleable.FineFilterView_ffv_confirmTextColor, confirmTextColorRes);
                }
                if (ta.hasValue(R.styleable.FineFilterView_ffv_confirmCornerRadius)) {
                    confirmCornerRadius = ta.getDimensionPixelSize(R.styleable.FineFilterView_ffv_confirmCornerRadius, (int) confirmCornerRadius);
                }

                // 重置按钮
                if (ta.hasValue(R.styleable.FineFilterView_ffv_resetBgColor)) {
                    resetBgColorRes = ta.getResourceId(R.styleable.FineFilterView_ffv_resetBgColor, resetBgColorRes);
                }
                if (ta.hasValue(R.styleable.FineFilterView_ffv_resetTextColor)) {
                    resetTextColorRes = ta.getResourceId(R.styleable.FineFilterView_ffv_resetTextColor, resetTextColorRes);
                }
                if (ta.hasValue(R.styleable.FineFilterView_ffv_resetCornerRadius)) {
                    resetCornerRadius = ta.getDimensionPixelSize(R.styleable.FineFilterView_ffv_resetCornerRadius, (int) resetCornerRadius);
                }

                // 关闭按钮
                if (ta.hasValue(R.styleable.FineFilterView_ffv_closeIconColor)) {
                    closeIconColorRes = ta.getResourceId(R.styleable.FineFilterView_ffv_closeIconColor, closeIconColorRes);
                }
                if (ta.hasValue(R.styleable.FineFilterView_ffv_closeIconSize)) {
                    closeIconSize = ta.getDimensionPixelSize(R.styleable.FineFilterView_ffv_closeIconSize, closeIconSize);
                }

                // 角标
                if (ta.hasValue(R.styleable.FineFilterView_ffv_badgeBgColor)) {
                    badgeBgColorRes = ta.getResourceId(R.styleable.FineFilterView_ffv_badgeBgColor, badgeBgColorRes);
                }
            } finally {
                ta.recycle();
            }
        }

        // 应用触发按钮样式
        applyTriggerStyle();

        // 初始化角标样式
        applyBadgeStyle();

        // 初始化弹窗
        initBottomSheet();

        // 点击触发按钮弹出弹窗
        tvTrigger.setOnClickListener(v -> showFilterSheet());
    }

    /**
     * 初始化BottomSheet弹窗（修复闪烁，保证点击有效）
     */
    private void initBottomSheet() {
        sheetDialog = new BottomSheetDialog(getContext());

        // 关键：禁用系统默认窗口动画，这是解决第一次闪烁的核心
        sheetDialog.getWindow().setWindowAnimations(0);

        View sheetView = LayoutInflater.from(getContext()).inflate(R.layout.layout_filter_sheet, null);
        sheetDialog.setContentView(sheetView);

        // 绑定视图
        containerFilters = sheetView.findViewById(R.id.container_filters);
        tvConfirm = sheetView.findViewById(R.id.tv_confirm);
        tvReset = sheetView.findViewById(R.id.tv_reset);
        ivClose = sheetView.findViewById(R.id.iv_close);
        nestedScrollView = sheetView.findViewById(R.id.nested_scroll_view);
        bottomButtonsContainer = sheetView.findViewById(R.id.bottom_buttons_container); // 获取底部按钮容器

        // 应用默认外观
        applyButtonStyle();
        applyCloseIconStyle();

        // 绑定点击事件
        ivClose.setOnClickListener(v -> dismissFilterSheet());
        tvReset.setOnClickListener(v -> resetTempFilter());
        tvConfirm.setOnClickListener(v -> confirmFilter());

        // 关键：在 setContentView 之后立即配置 Behavior
        configureBottomSheetBehavior();

        // 弹窗关闭监听
        sheetDialog.setOnDismissListener(dialog -> {
            if (dismissListener != null) {
                dismissListener.onDismiss();
            }
        });

        // 弹窗显示监听：在显示时重置状态，防止记忆全屏
        sheetDialog.setOnShowListener(dialog -> {
            // 同步正式状态到临时状态
            tempSelectedIndices.clear();
            tempSelectedIndices.putAll(officialSelectedIndices);
            buildFilterGroups();

            // 关键修复：确保选项和按钮都显示，并控制弹窗位置
            if (bottomSheetBehavior != null) {
                containerFilters.post(() -> {
                    int screenHeight = getResources().getDisplayMetrics().heightPixels;
                    int defaultPeekHeight = (int) (screenHeight * (peekHeightPercent / 100f));

                    // 获取内容高度（选项区域）
                    int contentHeight = containerFilters.getMeasuredHeight();

                    // 获取底部按钮区域高度
                    int bottomButtonsHeight = 0;
                    if (bottomButtonsContainer != null) {
                        // 强制测量底部按钮容器
                        bottomButtonsContainer.measure(
                                View.MeasureSpec.makeMeasureSpec(screenHeight, View.MeasureSpec.EXACTLY),
                                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                        );
                        bottomButtonsHeight = bottomButtonsContainer.getMeasuredHeight();
                    }

                    // 计算总高度（内容 + 底部按钮 + 更大的安全边距）
                    int totalHeight = contentHeight + bottomButtonsHeight + dp2px(64); // 增加安全边距到64dp

                    if (totalHeight < defaultPeekHeight) {
                        // 小内容模式：强制在底部，禁止拖拽
                        bottomSheetBehavior.setPeekHeight(totalHeight);
                        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                        bottomSheetBehavior.setDraggable(false);
                    } else {
                        // 大内容模式：标准行为
                        bottomSheetBehavior.setPeekHeight(defaultPeekHeight);
                        bottomSheetBehavior.setDraggable(true);
                        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                    }
                });
            }
        });
    }

    /**
     * 配置BottomSheetBehavior
     */
    private void configureBottomSheetBehavior() {
        if (sheetDialog != null) {
            bottomSheetBehavior = sheetDialog.getBehavior();

            int peekHeight = (int) (getResources().getDisplayMetrics().heightPixels * (peekHeightPercent / 100f));
            bottomSheetBehavior.setPeekHeight(peekHeight);
            bottomSheetBehavior.setFitToContents(fitToContents);
            bottomSheetBehavior.setSkipCollapsed(skipCollapsed);
            bottomSheetBehavior.setHideable(hideable);
            bottomSheetBehavior.setMaxHeight(getResources().getDisplayMetrics().heightPixels);
        }
    }

    // ======================== 外观配置方法（不用改） ========================
    /**
     * 设置确定按钮背景色（传colors.xml里的资源ID）
     * 例：setConfirmButtonBgColor(R.color.my_red)
     */
    public void setConfirmButtonBgColor(@ColorRes int colorRes) {
        this.confirmBgColorRes = colorRes;
        applyButtonStyle();
    }

    /**
     * 设置确定按钮文字颜色
     */
    public void setConfirmButtonTextColor(@ColorRes int colorRes) {
        this.confirmTextColorRes = colorRes;
        applyButtonStyle();
    }

    /**
     * 设置确定按钮圆角（单位dp）
     */
    public void setConfirmButtonCornerRadius(float radiusDp) {
        this.confirmCornerRadius = dp2px(radiusDp);
        applyButtonStyle();
    }

    /**
     * 设置重置按钮背景色
     */
    public void setResetButtonBgColor(@ColorRes int colorRes) {
        this.resetBgColorRes = colorRes;
        applyButtonStyle();
    }

    /**
     * 设置重置按钮文字颜色
     */
    public void setResetButtonTextColor(@ColorRes int colorRes) {
        this.resetTextColorRes = colorRes;
        applyButtonStyle();
    }

    /**
     * 设置重置按钮圆角（单位dp）
     */
    public void setResetButtonCornerRadius(float radiusDp) {
        this.resetCornerRadius = dp2px(radiusDp);
        applyButtonStyle();
    }

    /**
     * 设置关闭按钮图标颜色
     */
    public void setCloseIconColor(@ColorRes int colorRes) {
        this.closeIconColorRes = colorRes;
        applyCloseIconStyle();
    }

    /**
     * 设置关闭按钮图标大小（单位dp）
     */
    public void setCloseIconSize(float sizeDp) {
        this.closeIconSize = dp2px(sizeDp);
        applyCloseIconStyle();
    }

    /**
     * 设置关闭按钮图标资源
     */
    public void setCloseIconRes(@DrawableRes int iconRes) {
        this.closeIconRes = iconRes;
        applyCloseIconStyle();
    }

    /**
     * 设置触发按钮文案
     */
    public void setTriggerText(String text) {
        this.triggerText = text;
        applyTriggerStyle();
    }

    /**
     * 设置触发按钮文字颜色
     * @param colorRes 颜色资源ID，如 R.color.white
     */
    public void setTriggerTextColor(@ColorRes int colorRes) {
        this.triggerTextColorRes = colorRes;
        applyTriggerStyle();
    }

    /**
     * 设置触发按钮文字大小
     * @param textSizeSp 文字大小，单位sp，如 14
     */
    public void setTriggerTextSize(float textSizeSp) {
        this.triggerTextSizeSp = textSizeSp;
        applyTriggerStyle();
    }

    /**
     * 设置触发按钮背景色
     * @param colorRes 颜色资源ID，如 R.color.red
     */
    public void setTriggerBgColor(@ColorRes int colorRes) {
        this.triggerBgColorRes = colorRes;
        applyTriggerStyle();
    }

    /**
     * 设置触发按钮圆角
     * @param radiusDp 圆角大小，单位dp，如 18
     */
    public void setTriggerCornerRadius(float radiusDp) {
        this.triggerCornerRadiusDp = radiusDp;
        applyTriggerStyle();
    }

    /**
     * 设置是否自动调整按钮高度以适应文字
     */
    public void setAutoAdjustHeight(boolean autoAdjust) {
        this.autoAdjustHeight = autoAdjust;
        applyTriggerStyle();
    }

    /**
     * 设置固定高度（当autoAdjustHeight=false时生效）
     * @param heightDp 固定高度，单位dp
     */
    public void setFixedHeight(float heightDp) {
        this.fixedHeightDp = heightDp;
        this.autoAdjustHeight = false;
        applyTriggerStyle();
    }

    /**
     * 设置触发按钮样式（一次性设置多个属性）
     */
    public void setTriggerStyle(String text, @ColorRes int textColorRes,
                                float textSizeSp, @ColorRes int bgColorRes,
                                float cornerRadiusDp, boolean autoAdjustHeight) {
        this.triggerText = text;
        this.triggerTextColorRes = textColorRes;
        this.triggerTextSizeSp = textSizeSp;
        this.triggerBgColorRes = bgColorRes;
        this.triggerCornerRadiusDp = cornerRadiusDp;
        this.autoAdjustHeight = autoAdjustHeight;
        applyTriggerStyle();
    }

    /**
     * 设置角标背景色
     * @param colorRes 颜色资源ID，如 R.color.red
     */
    public void setBadgeBackgroundColor(@ColorRes int colorRes) {
        this.badgeBgColorRes = colorRes;
        applyBadgeStyle();
    }

    /**
     * 设置角标文字颜色
     */
    public void setBadgeTextColor(@ColorRes int colorRes) {
        if (tvBadge != null) {
            tvBadge.setTextColor(ContextCompat.getColor(getContext(), colorRes));
        }
    }

    /**
     * 设置BottomSheet半展开高度百分比（默认75%）
     * @param percent 屏幕高度百分比，如 75 表示75%
     */
    public void setPeekHeightPercent(int percent) {
        this.peekHeightPercent = percent;
        configureBottomSheetBehavior();
    }

    /**
     * 设置是否允许下滑关闭（默认true）
     * @param hideable true表示允许下滑关闭，false表示只能通过按钮/外部点击关闭
     */
    public void setHideable(boolean hideable) {
        this.hideable = hideable;
        configureBottomSheetBehavior();
    }

    /**
     * 设置是否跳过半展开状态（默认false）
     * @param skipCollapsed true表示下滑直接关闭，false表示下滑先回到半展开
     */
    public void setSkipCollapsed(boolean skipCollapsed) {
        this.skipCollapsed = skipCollapsed;
        configureBottomSheetBehavior();
    }

    // ======================== 内部方法：应用外观（不用改） ========================
    /**
     * 应用按钮外观（从资源读颜色，不会硬编码冲突）
     */
    private void applyButtonStyle() {
        Context context = getContext();
        // 确定按钮
        tvConfirm.setBackground(createRoundRectDrawable(
                ContextCompat.getColor(context, confirmBgColorRes),
                confirmCornerRadius
        ));
        tvConfirm.setTextColor(ContextCompat.getColor(context, confirmTextColorRes));

        // 重置按钮
        tvReset.setBackground(createRoundRectDrawable(
                ContextCompat.getColor(context, resetBgColorRes),
                resetCornerRadius
        ));
        tvReset.setTextColor(ContextCompat.getColor(context, resetTextColorRes));
    }

    /**
     * 应用关闭按钮外观
     */
    private void applyCloseIconStyle() {
        Context context = getContext();
        ivClose.setImageResource(closeIconRes);
        ivClose.setColorFilter(ContextCompat.getColor(context, closeIconColorRes));
        ViewGroup.LayoutParams params = ivClose.getLayoutParams();
        params.width = closeIconSize;
        params.height = closeIconSize;
        ivClose.setLayoutParams(params);
    }

    /**
     * 应用触发按钮的样式（更新版）
     */
    private void applyTriggerStyle() {
        if (tvTrigger == null) return;
        Context context = getContext();

        // 设置文案
        tvTrigger.setText(triggerText);

        // 设置文字颜色
        tvTrigger.setTextColor(ContextCompat.getColor(context, triggerTextColorRes));

        // 设置文字大小（sp）
        tvTrigger.setTextSize(TypedValue.COMPLEX_UNIT_SP, triggerTextSizeSp);

        // 关键：用 Paint 测真实文字高度（包含字体上下留白）
        Paint paint = tvTrigger.getPaint();
        Paint.FontMetrics fm = paint.getFontMetrics();
        float rawTextHeightPx = fm.descent - fm.ascent;

        // 再补一点安全边距（非常重要）
        int textHeightPx = (int) Math.ceil(rawTextHeightPx) + dp2px(2);

        int buttonHeightPx;
        float cornerRadiusPx;

        if (autoAdjustHeight) {
            int verticalPaddingPx = dp2px(8);
            buttonHeightPx = textHeightPx + verticalPaddingPx * 2;

            // 关键修改：优先使用用户设置的圆角
            if (triggerCornerRadiusDp > 0) {
                cornerRadiusPx = dp2px(triggerCornerRadiusDp);
            } else {
                cornerRadiusPx = buttonHeightPx / 2f; // 默认胶囊
            }

            int horizontalPaddingPx = dp2px(16);
            tvTrigger.setPadding(
                    horizontalPaddingPx,
                    verticalPaddingPx,
                    horizontalPaddingPx,
                    verticalPaddingPx
            );
        } else {
            // 固定高度
            buttonHeightPx = dp2px(fixedHeightDp);
            cornerRadiusPx = dp2px(triggerCornerRadiusDp);

            // 垂直居中（可能会裁剪，但至少不溢出）
            int horizontalPaddingPx = dp2px(16);
            int verticalPaddingPx = Math.max(
                    (buttonHeightPx - textHeightPx) / 2,
                    0
            );
            tvTrigger.setPadding(
                    horizontalPaddingPx,
                    verticalPaddingPx,
                    horizontalPaddingPx,
                    verticalPaddingPx
            );
        }

        // 设置高度
        ViewGroup.LayoutParams params = tvTrigger.getLayoutParams();
        if (params != null) {
            params.height = buttonHeightPx;
            tvTrigger.setLayoutParams(params);
        }

        // 背景
        tvTrigger.setBackground(createRoundRectDrawable(
                ContextCompat.getColor(context, triggerBgColorRes),
                cornerRadiusPx
        ));

        // 非常重要：关闭字体额外边距
        tvTrigger.setIncludeFontPadding(false);

        // 单行 + 居中
        tvTrigger.setSingleLine(true);
        tvTrigger.setEllipsize(android.text.TextUtils.TruncateAt.END);
        tvTrigger.setGravity(Gravity.CENTER);
    }

    /**
     * 应用角标样式（内部方法）
     */
    private void applyBadgeStyle() {
        if (tvBadge == null) return;

        // 创建圆角矩形背景
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(ContextCompat.getColor(getContext(), badgeBgColorRes));
        drawable.setCornerRadius(dp2px(8)); // 8dp圆角

        // 设置给角标
        tvBadge.setBackground(drawable);
    }

    /**
     * 创建圆角Drawable
     */
    private android.graphics.drawable.GradientDrawable createRoundRectDrawable(int color, float radius) {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    // ======================== 数据设置方法（新增Map支持） ========================
    /**
     * 通过 Map 添加单个筛选分组
     * @param groupKey 分组唯一标识
     * @param title 分组标题
     * @param optionsMap 选项 Map，key 为显示文本，value 为实际值
     */
    public void addFilterGroupFromMap(String groupKey, String title, Map<String, String> optionsMap) {
        List<FilterOption> options = new ArrayList<>();
        for (Map.Entry<String, String> entry : optionsMap.entrySet()) {
            options.add(new FilterOption(entry.getKey(), entry.getValue()));
        }
        FilterGroup group = new FilterGroup(groupKey, title, options);
        filterGroups.add(group);

        // 初始化选中状态：默认选中第一个选项
        officialSelectedIndices.put(groupKey, 0);
        updateBadge();
    }

    /**
     * 通过多个 Map 批量添加筛选分组
     * @param groupKeys 分组唯一标识列表
     * @param titles 分组标题列表
     * @param optionsMaps 选项 Map 列表
     */
    public void addFilterGroupsFromMaps(List<String> groupKeys, List<String> titles, List<Map<String, String>> optionsMaps) {
        if (groupKeys.size() != titles.size() || groupKeys.size() != optionsMaps.size()) {
            throw new IllegalArgumentException("groupKeys, titles, and optionsMaps must have the same size");
        }

        for (int i = 0; i < groupKeys.size(); i++) {
            addFilterGroupFromMap(groupKeys.get(i), titles.get(i), optionsMaps.get(i));
        }
    }

    /**
     * 设置筛选分组数据（必须先调用）
     * @param groups 筛选分组列表，顺序就是显示顺序
     */
    public void setFilterGroups(@NonNull List<FilterGroup> groups) {
        this.filterGroups.clear();
        this.filterGroups.addAll(groups);
        // 初始化正式状态：默认选中每个分组的第一个选项（全部）
        officialSelectedIndices.clear();
        for (FilterGroup group : groups) {
            officialSelectedIndices.put(group.groupKey, 0);
        }
        updateBadge();
    }

    /**
     * 设置确定按钮回调（必须调用，否则拿不到筛选结果）
     * @param listener 确定按钮点击回调
     */
    public void setOnFilterConfirmListener(OnFilterConfirmListener listener) {
        this.confirmListener = listener;
    }

    /**
     * 设置重置回调（可选）
     * @param listener 重置按钮点击回调
     */
    public void setOnFilterResetListener(OnFilterResetListener listener) {
        this.resetListener = listener;
    }

    /**
     * 设置关闭回调（可选）
     * @param listener 筛选框关闭回调
     */
    public void setOnFilterDismissListener(OnFilterDismissListener listener) {
        this.dismissListener = listener;
    }

    // ======================== 核心逻辑方法（不用改） ========================
    /**
     * 显示筛选弹窗（简化且稳定）
     */
    public void showFilterSheet() {
        if (!sheetDialog.isShowing()) {
            sheetDialog.show();
        }
    }

    /**
     * 关闭筛选弹窗
     */
    public void dismissFilterSheet() {
        if (sheetDialog.isShowing()) {
            sheetDialog.dismiss();
        }
    }

    /**
     * 构建筛选分组视图
     */
    private void buildFilterGroups() {
        containerFilters.removeAllViews();
        for (FilterGroup group : filterGroups) {
            View groupView = LayoutInflater.from(getContext()).inflate(R.layout.layout_filter_group, containerFilters, false);
            TextView tvGroupTitle = groupView.findViewById(R.id.tv_group_title);
            FlexboxLayout flexOptions = groupView.findViewById(R.id.flex_options);

            // 设置分组标题
            tvGroupTitle.setText(group.title);

            // 添加选项按钮
            int selectedIndex = tempSelectedIndices.getOrDefault(group.groupKey, 0);
            for (int i = 0; i < group.options.size(); i++) {
                final int index = i;
                FilterOption option = group.options.get(index);
                TextView optionView = createOptionView(option, index == selectedIndex);
                // 选项点击事件
                optionView.setOnClickListener(v -> {
                    tempSelectedIndices.put(group.groupKey, index);
                    // 更新同组其他选项状态
                    for (int j = 0; j < flexOptions.getChildCount(); j++) {
                        View child = flexOptions.getChildAt(j);
                        if (child instanceof TextView) {
                            child.setSelected(j == index);
                        }
                    }
                    bounceView(optionView);
                });
                // 添加选项到Flexbox
                FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(dp2px(4), dp2px(4), dp2px(4), dp2px(4));
                flexOptions.addView(optionView, params);
            }
            containerFilters.addView(groupView);
        }
    }

    /**
     * 创建单个选项按钮（重点：文字颜色用selector，不会和背景冲突）
     */
    private TextView createOptionView(FilterOption option, boolean isSelected) {
        TextView optionView = new TextView(getContext());
        optionView.setText(option.label);
        optionView.setTextSize(13);
        optionView.setPadding(dp2px(12), dp2px(6), dp2px(12), dp2px(6));
        // 背景用selector，文字颜色也用selector，完全解耦
        optionView.setBackgroundResource(R.drawable.selector_filter_option);
        optionView.setTextColor(ContextCompat.getColorStateList(getContext(), R.color.selector_filter_option_text));
        optionView.setSelected(isSelected);
        optionView.setClickable(true);
        optionView.setFocusable(true);
        return optionView;
    }

    /**
     * 重置临时筛选状态
     */
    private void resetTempFilter() {
        tempSelectedIndices.clear();
        for (String key : officialSelectedIndices.keySet()) {
            tempSelectedIndices.put(key, 0);
        }
        buildFilterGroups();
        if (resetListener != null) {
            resetListener.onReset();
        }
    }

    /**
     * 确认筛选（同步临时状态到正式状态）
     */
    private void confirmFilter() {
        officialSelectedIndices.clear();
        officialSelectedIndices.putAll(tempSelectedIndices);
        updateBadge();
        if (confirmListener != null) {
            List<String> selectedValues = new ArrayList<>();
            Map<String, String> selectedMap = new HashMap<>();
            for (FilterGroup group : filterGroups) {
                int index = officialSelectedIndices.getOrDefault(group.groupKey, 0);
                FilterOption option = group.options.get(index);
                selectedMap.put(group.groupKey, option.value);
                if (!option.value.isEmpty()) {
                    selectedValues.add(option.value);
                }
            }
            confirmListener.onConfirm(selectedValues, selectedMap);
        }
        dismissFilterSheet();
    }

    /**
     * 更新角标显示
     */
    private void updateBadge() {
        int count = 0;
        for (int index : officialSelectedIndices.values()) {
            if (index > 0) count++;
        }
        if (count > 0) {
            tvBadge.setVisibility(VISIBLE);
            tvBadge.setText(String.valueOf(count));
        } else {
            tvBadge.setVisibility(GONE);
        }
    }

    /**
     * 弹性动画
     */
    private void bounceView(View view) {
        SpringAnimation scaleX = new SpringAnimation(view, SpringAnimation.SCALE_X, 1f);
        SpringAnimation scaleY = new SpringAnimation(view, SpringAnimation.SCALE_Y, 1f);
        SpringForce force = new SpringForce(1f)
                .setStiffness(bounceStiffness)
                .setDampingRatio(bounceDampingRatio);
        scaleX.setSpring(force);
        scaleY.setSpring(force);
        view.setScaleX(0.8f);
        view.setScaleY(0.8f);
        scaleX.start();
        scaleY.start();
    }

    // ======================== 工具方法（不用改） ========================
    private int dp2px(float dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getContext().getResources().getDisplayMetrics()
        );
    }

    private float px2dp(int px) {
        return px / getResources().getDisplayMetrics().density;
    }

    private float px2sp(int px) {
        return px / getResources().getDisplayMetrics().scaledDensity;
    }

    /**
     * 获取已选数量
     * @return 当前已选筛选条件数量
     */
    public int getSelectedCount() {
        int count = 0;
        for (int index : officialSelectedIndices.values()) {
            if (index > 0) count++;
        }
        return count;
    }

    /**
     * 重置所有筛选状态
     */
    public void resetAll() {
        officialSelectedIndices.clear();
        for (FilterGroup group : filterGroups) {
            officialSelectedIndices.put(group.groupKey, 0);
        }
        updateBadge();
    }

    /**
     * 销毁资源，避免内存泄漏
     * 建议在Activity/Fragment的onDestroy中调用
     */
    public void destroy() {
        if (sheetDialog != null && sheetDialog.isShowing()) {
            sheetDialog.dismiss();
        }
        sheetDialog = null;
        confirmListener = null;
        resetListener = null;
        dismissListener = null;
    }
}