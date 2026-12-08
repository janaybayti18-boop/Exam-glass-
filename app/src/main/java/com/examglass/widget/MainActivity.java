package com.examglass.widget;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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
import java.time.ZonedDateTime;
public class MainActivity extends Activity {
    private TextView status;
    private Button dateButton,timeButton;
    private int year,month,day,hour,minute;
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.parseColor("#E5E5E5"));t.setPadding(0,dp(8),0,dp(8));return t;}
    private void loadDraft(long target){ZonedDateTime z=Countdown.local(target);year=z.getYear();month=z.getMonthValue();day=z.getDayOfMonth();hour=z.getHour();minute=z.getMinute();}
    private long draft(){return Countdown.target(year,month,day,hour,minute);}
    private void showDraft(){Countdown c=new Countdown(draft(),0);dateButton.setText(c.format("EEEE, dd MMMM yyyy"));timeButton.setText(c.format("h:mm a")+" IST");}
    private void showStatus(){Countdown c=ExamSettings.load(this);long n=System.currentTimeMillis();status.setText("Saved exam: "+c.format("dd MMM yyyy · h:mm a")+" IST\n"+(c.remaining(n)==0?"All the best!":String.format(java.util.Locale.ENGLISH,"%d days · %02d:%02d:%02d remaining",c.days(n),c.clockSeconds(n)/3600,c.clockSeconds(n)/60%60,c.clockSeconds(n)%60)));}
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        loadDraft(saved==null?ExamSettings.load(this).end:saved.getLong("draft",ExamSettings.load(this).end));
        ScrollView scroll=new ScrollView(this);
        LinearLayout layout=new LinearLayout(this); layout.setOrientation(LinearLayout.VERTICAL);layout.setPadding(dp(24),dp(50),dp(24),dp(24)); layout.setGravity(Gravity.CENTER_HORIZONTAL); scroll.addView(layout);
        layout.addView(label("ExamGlass Premium",30));layout.addView(label("Set your exam countdown",20));
        status=label("",16);layout.addView(status);
        layout.addView(label("Exam date",15));
        dateButton=new Button(this);layout.addView(dateButton);
        dateButton.setOnClickListener(v->{DatePickerDialog dialog=new DatePickerDialog(this,(picker,y,m,d)->{year=y;month=m+1;day=d;showDraft();},year,month-1,day);dialog.show();});
        layout.addView(label("Exam starting time (IST)",15));
        timeButton=new Button(this);layout.addView(timeButton);
        timeButton.setOnClickListener(v->new TimePickerDialog(this,(picker,h,m)->{hour=h;minute=m;showDraft();},hour,minute,false).show());
        Button save=new Button(this);save.setText("Save exam date & time");layout.addView(save);
        save.setOnClickListener(v->{long end=draft();if(end<=System.currentTimeMillis()){Toast.makeText(this,"Please select an exam in the future.",Toast.LENGTH_LONG).show();return;}ExamSettings.save(this,end);ExamWidget.refresh(this);showStatus();Toast.makeText(this,"Countdown updated",Toast.LENGTH_SHORT).show();});
        Button reset=new Button(this);reset.setText("Use original board exam date");layout.addView(reset);reset.setOnClickListener(v->{loadDraft(Countdown.END);showDraft();});
        layout.addView(label("The widget shows days, hours, minutes and seconds together from the start. Enable precise countdown switches for reliable day rollover.",15));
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
        layout.addView(label("No ads. No internet permission. Exact alarms are optional but recommended for precise transitions.",14));
        setContentView(scroll);showDraft();showStatus();
    }
    @Override protected void onSaveInstanceState(Bundle out){out.putLong("draft",draft());super.onSaveInstanceState(out);}
    @Override protected void onResume(){super.onResume();if(status!=null)showStatus();ExamWidget.refresh(this);}
}
