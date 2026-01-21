package com.sivon.learndemo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.sivon.annotations.ViewBind;
import com.sivon.api.ViewBinder;

public class MainActivity extends AppCompatActivity {

    // 使用@ViewBind注解直接绑定View，无需findViewById

    // 使用资源名称字符串
    @ViewBind("textView")
    TextView myTextView;

    @ViewBind("button")
    Button myButton;

    @ViewBind("editText")
    EditText myEditText;


    private ViewBinder<MainActivity> viewBinder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // 初始化View绑定器
        viewBinder = new MainActivity_ViewBinder(); // 自动生成的类
        viewBinder.bind(this); // 自动绑定所有标记的View

        // 现在可以直接使用这些View，无需findViewById
        myTextView.setText("Hello World!");
        myButton.setOnClickListener(v -> {
            myTextView.setText(myEditText.getText().toString());
        });

    }
}