package com.examglass.widget;
import android.app.Activity;
import android.app.AlarmManager;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;
public class MainActivity extends Activity {
    private TextView status;
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.parseColor("#E2EFFF"));t.setPadding(0,dp(8),0,dp(8));return t;}
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        ScrollView scroll=new ScrollView(this);
        LinearLayout layout=new LinearLayout(this); layout.setOrientation(LinearLayout.VERTICAL);layout.setPadding(dp(24),dp(50),dp(24),dp(24)); layout.setGravity(Gravity.CENTER_HORIZONTAL); scroll.addView(layout);
        layout.addView(label("ExamGlass",34));layout.addView(label("First board exam",20));layout.addView(label("23 February 2027 · 10:00 AM IST",16));
        status=label("",18);layout.addView(status);
        layout.addView(label("Add the widget to your home screen. It counts days until the final 24 hours, then shows a live timer.",15));
        Button add=new Button(this);add.setText("Add home-screen widget");layout.addView(add);add.setOnClickListener(v->{
            AppWidgetManager m=AppWidgetManager.getInstance(this);
            if(m.isRequestPinAppWidgetSupported()) m.requestPinAppWidget(new ComponentName(this,ExamWidget.class),null,null);
            else Toast.makeText(this,"Long-press your home screen, tap Widgets, then choose ExamGlass.",Toast.LENGTH_LONG).show();
        });
        Button alarms=new Button(this);alarms.setText("Enable precise countdown switches");layout.addView(alarms);alarms.setOnClickListener(v->{
            if(Build.VERSION.SDK_INT>=31 && !((AlarmManager)getSystemService(ALARM_SERVICE)).canScheduleExactAlarms()){
                try{startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName())));}catch(Exception e){Toast.makeText(this,"Find ExamGlass under Alarms & reminders in Settings.",Toast.LENGTH_LONG).show();}
            }else Toast.makeText(this,"Precise countdown switches enabled.",Toast.LENGTH_SHORT).show();
        });
        layout.addView(label("No ads. No internet permission. On some phones, battery settings can delay widget updates. Exact alarms are optional but recommended for precise transitions.",14));
        setContentView(scroll);
    }
    @Override protected void onResume(){super.onResume();if(status!=null){long n=System.currentTimeMillis(); status.setText(Countdown.remaining(n)==0?"All the best!":Countdown.days(n)+" day(s) remaining (rounded up)");}ExamWidget.refresh(this);}
}
