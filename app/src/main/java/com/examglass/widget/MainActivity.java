package com.examglass.widget;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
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
import android.text.InputFilter;
import android.view.Gravity;
import android.widget.*;
import java.time.ZonedDateTime;

public class MainActivity extends Activity {
    private TextView status;
    private Button dateButton,timeButton;
    private EditText title;
    private Spinner mode;
    private CheckBox showDate,showProgress,showTitle;
    private int year,month,day,hour,minute;
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private TextView label(String s,int size){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);
        t.setTextColor(Color.parseColor("#E5E5E5"));t.setPadding(0,dp(8),0,dp(8));return t;
    }
    private void loadDraft(long target){
        ZonedDateTime z=target>0?Countdown.local(target):ZonedDateTime.now().plusDays(1).withSecond(0).withNano(0);
        year=z.getYear();month=z.getMonthValue();day=z.getDayOfMonth();hour=z.getHour();minute=z.getMinute();
    }
    private long draft(){return Countdown.target(year,month,day,hour,minute);}
    private void showDraft(){
        Countdown c=new Countdown(draft(),0);dateButton.setText(c.format("EEEE, dd MMMM yyyy"));
        timeButton.setText(c.format("h:mm a z"));
    }
    private void showStatus(){
        Countdown c=ExamSettings.load(this).countdown;
        long n=System.currentTimeMillis();
        status.setText(!c.configured()?"No countdown set yet. Choose your own date and time.":
            "Saved: "+c.format("dd MMM yyyy · h:mm a z")+"\n"+(c.remaining(n)==0?"Countdown complete.":c.days(n)+" day(s) remaining (rounded up)"));
    }
    private CheckBox checkbox(LinearLayout parent,String label,boolean checked){
        CheckBox box=new CheckBox(this);box.setText(label);box.setTextColor(Color.parseColor("#E5E5E5"));
        box.setChecked(checked);parent.addView(box);return box;
    }
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        ExamSettings settings=ExamSettings.load(this);
        loadDraft(saved==null?settings.countdown.end:saved.getLong("draft",settings.countdown.end));
        ScrollView scroll=new ScrollView(this);
        LinearLayout layout=new LinearLayout(this);layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(24),dp(40),dp(24),dp(24));layout.setGravity(Gravity.CENTER_HORIZONTAL);scroll.addView(layout);
        layout.addView(label("ExamGlass",34));layout.addView(label("Create your countdown",20));
        status=label("",16);layout.addView(status);
        layout.addView(label("Countdown name",15));
        title=new EditText(this);title.setSingleLine(true);title.setTextColor(Color.WHITE);
        title.setFilters(new InputFilter[]{new InputFilter.LengthFilter(40)});
        title.setHint("Exam countdown");title.setText(saved==null?settings.title:saved.getString("title",settings.title));
        layout.addView(title,new LinearLayout.LayoutParams(-1,-2));
        layout.addView(label("Target date",15));
        dateButton=new Button(this);layout.addView(dateButton);
        dateButton.setOnClickListener(v->new DatePickerDialog(this,(picker,y,m,d)->{
            year=y;month=m+1;day=d;showDraft();},year,month-1,day).show());
        layout.addView(label("Target time (your device time zone)",15));
        timeButton=new Button(this);layout.addView(timeButton);
        timeButton.setOnClickListener(v->new TimePickerDialog(this,(picker,h,m)->{
            hour=h;minute=m;showDraft();},hour,minute,false).show());

        layout.addView(label("Countdown display",18));
        mode=new Spinner(this);
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,
                new String[]{"Days only","Days + live hours, minutes, seconds","Live total hours, minutes, seconds"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);mode.setAdapter(adapter);
        mode.setSelection(saved==null?settings.mode:saved.getInt("mode",settings.mode));
        layout.addView(mode,new LinearLayout.LayoutParams(-1,-2));
        layout.addView(label("Choose what your widget shows. The display never switches modes automatically.",14));
        layout.addView(label("Widget details",18));
        showTitle=checkbox(layout,"Show countdown name",saved==null?settings.showTitle:saved.getBoolean("show_title",settings.showTitle));
        showDate=checkbox(layout,"Show target date and time",saved==null?settings.showDate:saved.getBoolean("show_date",settings.showDate));
        showProgress=checkbox(layout,"Show progress bar",saved==null?settings.showProgress:saved.getBoolean("show_progress",settings.showProgress));
        Button save=new Button(this);save.setText("Save countdown settings");layout.addView(save);
        save.setOnClickListener(v->{
            long end=draft();
            if(end<=System.currentTimeMillis()){Toast.makeText(this,"Please select a target in the future.",Toast.LENGTH_LONG).show();return;}
            ExamSettings.save(this,end,mode.getSelectedItemPosition(),title.getText().toString(),showDate.isChecked(),showProgress.isChecked(),showTitle.isChecked());
            ExamWidget.refreshAsync(this);showStatus();Toast.makeText(this,"Countdown updated",Toast.LENGTH_SHORT).show();
        });
        Button clear=new Button(this);clear.setText("Clear countdown");layout.addView(clear);
        clear.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Clear countdown?").setMessage("This removes the saved target date.")
            .setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,i)->{
                ExamSettings.clear(this);loadDraft(0);showDraft();showStatus();ExamWidget.refreshAsync(this);
            }).show());

        layout.addView(label("Home screen widget",18));
        layout.addView(label("Long-press the widget and drag the resize handles to make it small or large. Compact sizes keep the timer visible and hide optional details; the glass automatically adapts to your wallpaper.",14));
        Button add=new Button(this);add.setText("Add home-screen widget");layout.addView(add);
        add.setOnClickListener(v->{
            AppWidgetManager m=AppWidgetManager.getInstance(this);
            if(m.isRequestPinAppWidgetSupported())m.requestPinAppWidget(new ComponentName(this,ExamWidget.class),null,null);
            else Toast.makeText(this,"Long-press your home screen, tap Widgets, then choose ExamGlass.",Toast.LENGTH_LONG).show();
        });
        Button alarms=new Button(this);alarms.setText("Enable precise countdown updates");layout.addView(alarms);
        alarms.setOnClickListener(v->{
            if(Build.VERSION.SDK_INT>=31&&!((AlarmManager)getSystemService(ALARM_SERVICE)).canScheduleExactAlarms()){
                try{startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName())));}
                catch(Exception e){Toast.makeText(this,"Find ExamGlass under Alarms & reminders in Settings.",Toast.LENGTH_LONG).show();}
            }else Toast.makeText(this,"Precise countdown updates enabled.",Toast.LENGTH_SHORT).show();
        });
        layout.addView(label("No ads. No internet or wallpaper-photo access. Alarm access is optional but recommended for accurate day changes.",14));
        setContentView(scroll);showDraft();showStatus();
    }
    @Override protected void onSaveInstanceState(Bundle out){
        out.putLong("draft",draft());out.putString("title",title.getText().toString());out.putInt("mode",mode.getSelectedItemPosition());
        out.putBoolean("show_title",showTitle.isChecked());out.putBoolean("show_date",showDate.isChecked());out.putBoolean("show_progress",showProgress.isChecked());
        super.onSaveInstanceState(out);
    }
    @Override protected void onResume(){super.onResume();if(status!=null)showStatus();ExamWidget.refreshAsync(this);}
}
