package com.example.sdcardfiledemo;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class SDcardFileDemoActivity extends Activity {

    private static String randomNumbersString = "";
    private TextView displayView;
    private TextView labelView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // 确保这里对应上面的xml文件名

        Button randomButton = (Button)findViewById(R.id.random);
        Button writeButton = (Button)findViewById(R.id.write);
        displayView = (TextView)findViewById(R.id.display);
        labelView = (TextView)findViewById(R.id.label);

        randomButton.setOnClickListener(randomButtonListener);
        writeButton.setOnClickListener(writeButtonListener);
    }

    OnClickListener randomButtonListener = new OnClickListener() {
        @Override
        public void onClick(View v) {
            randomNumbersString = "";
            for (int i = 0 ; i<10; i++){
                randomNumbersString += Math.random() + "\n";
            }
            displayView.setText(randomNumbersString);
            labelView.setText("随机数已生成，等待写入...");
        }
    };

    OnClickListener writeButtonListener = new OnClickListener() {
        @Override
        public void onClick(View v) {
            if (randomNumbersString.equals("")) {
                Toast.makeText(SDcardFileDemoActivity.this, "请先生成随机数", Toast.LENGTH_SHORT).show();
                return;
            }

            String fileName = "SdcardFile-" + System.currentTimeMillis() + ".txt";

            // 【资深工程师注释】
            // 老师的原代码是: File dir = new File("/sdcard/");
            // 这在Android 10+上会因为权限问题直接崩溃。
            // 下面这行代码获取的是 /sdcard/Android/data/包名/files/ 目录
            // 这是现代Android开发推荐的写法，不需要额外申请危险权限即可写入。
            File dir = getExternalFilesDir(null);

            if (dir != null && !dir.exists()) {
                dir.mkdirs();
            }

            if (dir != null && dir.canWrite()) {
                File newFile = new File(dir, fileName); // 使用 (dir, filename) 构造函数更安全
                FileOutputStream fos  = null;
                try {
                    boolean createSuccess = newFile.createNewFile();
                    // 如果文件存在或者创建成功，且可写
                    if (createSuccess || newFile.exists()) {
                        fos  = new FileOutputStream(newFile);
                        fos.write(randomNumbersString.getBytes());

                        // 修复了老师代码里的乱码：ļдSD -> 文件已写入SD卡
                        String successMsg = fileName + " 文件已写入SD卡";
                        labelView.setText(successMsg);
                        Toast.makeText(SDcardFileDemoActivity.this, "写入成功！", Toast.LENGTH_SHORT).show();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    labelView.setText("写入失败: " + e.getMessage());
                } finally {
                    if (fos != null) {
                        try {
                            fos.flush();
                            fos.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            } else {
                labelView.setText("SD卡不可用或无法写入");
            }
        }
    };
}
