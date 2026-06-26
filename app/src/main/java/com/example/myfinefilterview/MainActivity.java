package com.example.myfinefilterview;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import com.example.finefilterview.FineFilterView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private FineFilterView fineFilterView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fineFilterView = findViewById(R.id.fineFilterView);

        // 1. 准备筛选数据（按你的实际需求改）
        List<FineFilterView.FilterGroup> groups = new ArrayList<>();

        // 排序分组-o
        List<FineFilterView.FilterOption> oOptions = new ArrayList<>();
        oOptions.add(new FineFilterView.FilterOption("受欢迎", "")); // 第一个必须是「全部」，值为空
        oOptions.add(new FineFilterView.FilterOption("最热门", "o=t"));
        oOptions.add(new FineFilterView.FilterOption("观看量", "o=mv"));
        oOptions.add(new FineFilterView.FilterOption("视频量", "o=nv"));
        groups.add(new FineFilterView.FilterGroup("o", "排序", oOptions));

        // 表演者分组-performerType
        List<FineFilterView.FilterOption> performerTypeOptions = new ArrayList<>();
        performerTypeOptions.add(new FineFilterView.FilterOption("全部", "")); // 第一个必须是「全部」，值为空
        performerTypeOptions.add(new FineFilterView.FilterOption("职业明星", "performerType=pornstar"));
        performerTypeOptions.add(new FineFilterView.FilterOption("素人网红", "performerType=amateur"));
        groups.add(new FineFilterView.FilterGroup("performerType", "表演者类型", performerTypeOptions));



        // 2. 设置筛选数据到View
        fineFilterView.setFilterGroups(groups);

        // 3. （可选）修改外观（不调用就用默认样式）
        //fineFilterView.setConfirmButtonBgColor(R.color.red); // 假设你有自定义的红色
        //fineFilterView.setCloseIconColor(R.color.black); // 关闭按钮图标黑色
        // 可选：调整圆角（和按钮高度36dp匹配，18dp就是半圆角）
        //fineFilterView.setTriggerCornerRadius(8);
        // 设置角标为蓝色
        //.setBadgeBackgroundColor(R.color.blue);
        //fineFilterView.setTriggerText("多重筛选");
        //fineFilterView.setTriggerTextColor(R.color.white);
        //fineFilterView.setTriggerTextSize(20); // 单位sp
        //fineFilterView.setTriggerBgColor(R.color.red);
        //fineFilterView.setTriggerCornerRadius(8);
        //fineFilterView.setAutoAdjustHeight(false);


        // 4. 设置确定按钮回调（核心，拿到筛选结果后自己处理）
        fineFilterView.setOnFilterConfirmListener((selectedValues, selectedMap) -> {
            // selectedValues：所有非空参数，直接拼URL用
            // 比如：["hair=blonde", "gender=female"]
            StringBuilder urlParams = new StringBuilder();
            for (int i = 0; i < selectedValues.size(); i++) {
                if (i > 0) urlParams.append("&");
                urlParams.append(selectedValues.get(i));
            }
            String finalUrl = "https://xxx.com/list?" + urlParams.toString();
            Log.d("MyLog", "url:"+finalUrl);
        });

        // 5. （可选）设置重置回调
        fineFilterView.setOnFilterResetListener(() -> {
            // TODO: 你自己完成重置后的逻辑，比如清空列表、重新请求全部数据
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 避免内存泄漏，销毁时调用
        fineFilterView.destroy();
    }
}
