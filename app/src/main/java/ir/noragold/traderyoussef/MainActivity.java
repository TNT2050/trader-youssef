package ir.noragold.traderyoussef;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import java.text.DecimalFormat;

public class MainActivity extends Activity {
    private final int BG=Color.rgb(8,14,25), PANEL=Color.rgb(19,29,46), GOLD=Color.rgb(225,184,91), WHITE=Color.rgb(241,244,249), MUTED=Color.rgb(155,169,190), GREEN=Color.rgb(67,201,143), RED=Color.rgb(245,100,105);
    private EditText balance,entry,exit,stop,lots,contract,leverage,mc,so;
    private TextView result,marginResult,riskResult,rrResult,status;
    private boolean isBuy=true,dmr=false,isFa=true;
    private final DecimalFormat fmt=new DecimalFormat("#,##0.00");

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        isFa=getPreferences(0).getBoolean("fa",true);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(18),dp(14),dp(18),dp(24));root.setBackgroundColor(BG);
        root.setLayoutDirection(isFa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
        scroll.addView(root);setContentView(scroll);

        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.setOrientation(LinearLayout.HORIZONTAL);root.addView(top,new LinearLayout.LayoutParams(-1,dp(54)));
        TextView logo=text("TY",19,BG,true);logo.setGravity(Gravity.CENTER);logo.setBackground(round(GOLD,50));top.addView(logo,new LinearLayout.LayoutParams(dp(46),dp(46)));
        LinearLayout brandBox=new LinearLayout(this);brandBox.setOrientation(LinearLayout.VERTICAL);brandBox.setPadding(dp(10),0,0,0);top.addView(brandBox,new LinearLayout.LayoutParams(0,-2,1));
        brandBox.addView(text("TRADER YOUSSEF",19,GOLD,true));
        brandBox.addView(text(tr("ماشین‌حساب معاملات طلا","GOLD TRADING CALCULATOR"),10,MUTED,false));
        Button lang=smallButton(isFa?"EN":"فا");top.addView(lang,new LinearLayout.LayoutParams(dp(54),dp(40)));
        lang.setOnClickListener(v->{isFa=!isFa;getPreferences(0).edit().putBoolean("fa",isFa).apply();recreate();});

        addGap(root,12);
        LinearLayout side=new LinearLayout(this);side.setOrientation(LinearLayout.HORIZONTAL);side.setPadding(dp(4),dp(4),dp(4),dp(4));side.setBackground(round(PANEL,14));root.addView(side);
        Button buy=button(tr("خرید  BUY","BUY"),true),sell=button(tr("فروش  SELL","SELL"),false);
        side.addView(buy,new LinearLayout.LayoutParams(0,dp(50),1));side.addView(sell,new LinearLayout.LayoutParams(0,dp(50),1));
        buy.setOnClickListener(v->{isBuy=true;styleSide(buy,sell);calculate();});
        sell.setOnClickListener(v->{isBuy=false;styleSide(buy,sell);calculate();});

        LinearLayout prices=panel(root,tr("مشخصات معامله","TRADE DETAILS"));
        entry=field(prices,tr("قیمت ورود","Entry price"),"3721");
        exit=field(prices,tr("قیمت خروج / هدف","Exit / target price"),"3722");
        stop=field(prices,tr("حد ضرر","Stop loss"),"3715");
        lots=field(prices,tr("حجم لات (دستی)","Lot size (manual)"),"0.01");
        prices.addView(text(tr("انتخاب سریع لات","QUICK LOTS"),11,MUTED,true));
        LinearLayout lotRow=new LinearLayout(this);lotRow.setOrientation(LinearLayout.HORIZONTAL);prices.addView(lotRow);
        String[] lotVals={"0.01","0.02","0.03","0.05","0.10"};
        for(String val:lotVals){Button bt=smallButton(val);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(40),1);lp.setMargins(dp(2),dp(5),dp(2),0);lotRow.addView(bt,lp);bt.setOnClickListener(v->{lots.setText(val);calculate();});}
        contract=field(prices,tr("حجم قرارداد (اونس در هر لات)","Contract size (oz per 1.00 lot)"),"100");

        LinearLayout account=panel(root,tr("موجودی و اهرم","BALANCE & LEVERAGE"));
        balance=field(account,tr("موجودی حساب (دلار)","Account balance (USD)"),"");
        balance.setHint(tr("موجودی را وارد کنید","Enter account balance"));
        leverage=field(account,tr("اهرم پایه (مثلاً 500)","Base leverage (e.g. 500)"),"500");
        CheckBox dmrBox=new CheckBox(this);dmrBox.setText(tr("اهرم موقت DMR (1:200)","Temporary DMR leverage (1:200)"));dmrBox.setTextColor(WHITE);dmrBox.setButtonTintList(android.content.res.ColorStateList.valueOf(GOLD));account.addView(dmrBox);
        dmrBox.setOnCheckedChangeListener((v,checked)->{dmr=checked;calculate();});

        LinearLayout thresholds=panel(root,tr("سطوح هشدار مارجین","MARGIN THRESHOLDS"));
        mc=field(thresholds,tr("سطح مارجین کال (%)","Margin Call level (%)"),"50");
        so=field(thresholds,tr("سطح استاپ اوت (%)","Stop Out level (%)"),"20");

        Button calc=button(tr("محاسبه","CALCULATE"),true);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(50));cp.setMargins(0,dp(16),0,dp(12));root.addView(calc,cp);
        calc.setOnClickListener(v->{hideKeyboard();calculate();});

        LinearLayout output=panel(root,tr("نتیجه محاسبات","CALCULATION RESULTS"));
        result=valueRow(output,tr("سود / زیان ناخالص","Gross profit / loss"));
        marginResult=valueRow(output,tr("مارجین موردنیاز","Required margin"));
        riskResult=valueRow(output,tr("ریسک تا حد ضرر","Risk to stop loss"));
        rrResult=valueRow(output,tr("نسبت ریسک به بازده","Risk / reward ratio"));
        status=text(tr("اطلاعات معامله را وارد و محاسبه کنید.","Enter trade values and calculate."),12,MUTED,true);status.setPadding(0,dp(12),0,dp(4));output.addView(status);
        // The long explanatory footer is intentionally hidden to keep the screen clean.
        calculate();
    }

    private String tr(String fa,String en){return isFa?fa:en;}
    private LinearLayout panel(LinearLayout parent,String title){LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(14),dp(12),dp(14),dp(14));box.setBackground(round(PANEL,16));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(10),0,0);parent.addView(box,p);TextView t=text(title,13,GOLD,true);t.setPadding(0,0,0,dp(8));box.addView(t);return box;}
    private EditText field(LinearLayout parent,String label,String value){TextView l=text(label,12,MUTED,false);l.setPadding(0,dp(8),0,dp(4));parent.addView(l);EditText e=new EditText(this);e.setSingleLine(true);e.setText(value);e.setTextColor(WHITE);e.setHintTextColor(MUTED);e.setTextSize(16);e.setSelectAllOnFocus(true);e.setInputType(8194);e.setPadding(dp(12),0,dp(12),0);e.setBackground(round(Color.rgb(10,18,31),10));parent.addView(e,new LinearLayout.LayoutParams(-1,dp(46)));e.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){}public void afterTextChanged(android.text.Editable s){calculate();}});return e;}
    private TextView valueRow(LinearLayout p,String label){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(8),0,dp(8));TextView l=text(label,13,MUTED,false);TextView v=text("—",15,WHITE,true);row.addView(l,new LinearLayout.LayoutParams(0,-2,1));row.addView(v);p.addView(row);View line=new View(this);line.setBackgroundColor(Color.rgb(42,55,75));p.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));return v;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setGravity(isFa?Gravity.RIGHT:Gravity.LEFT);return t;}
    private Button button(String s,boolean active){Button b=new Button(this);b.setText(s);b.setTextSize(14);b.setAllCaps(false);b.setTextColor(active?BG:WHITE);b.setBackground(round(active?GOLD:PANEL,12));return b;}
    private Button smallButton(String s){Button b=new Button(this);b.setText(s);b.setTextSize(11);b.setAllCaps(false);b.setMinWidth(0);b.setPadding(0,0,0,0);b.setTextColor(GOLD);b.setBackground(round(Color.rgb(10,18,31),9));return b;}
    private void styleSide(Button b,Button s){b.setBackground(round(isBuy?GOLD:PANEL,12));b.setTextColor(isBuy?BG:WHITE);s.setBackground(round(isBuy?PANEL:GOLD,12));s.setTextColor(isBuy?WHITE:BG);}
    private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private void addGap(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+0.5f);}
    private double num(EditText e,double fallback){try{return Double.parseDouble(e.getText().toString().trim().replace(",",""));}catch(Exception ex){return fallback;}}
    private String money(double x){return (x<0?"-":"")+"$"+fmt.format(Math.abs(x));}
    private void hideKeyboard(){try{((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(entry.getWindowToken(),0);}catch(Exception ignored){}}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);save(out,"balance",balance);save(out,"entry",entry);save(out,"exit",exit);save(out,"stop",stop);save(out,"lots",lots);save(out,"contract",contract);save(out,"leverage",leverage);save(out,"mc",mc);save(out,"so",so);out.putBoolean("isBuy",isBuy);}
    private void save(Bundle b,String key,EditText e){if(e!=null)b.putString(key,e.getText().toString());}
    @Override protected void onRestoreInstanceState(Bundle b){super.onRestoreInstanceState(b);restore(b,"balance",balance);restore(b,"entry",entry);restore(b,"exit",exit);restore(b,"stop",stop);restore(b,"lots",lots);restore(b,"contract",contract);restore(b,"leverage",leverage);restore(b,"mc",mc);restore(b,"so",so);isBuy=b.getBoolean("isBuy",true);calculate();}
    private void restore(Bundle b,String key,EditText e){if(e!=null&&b.containsKey(key))e.setText(b.getString(key));}

    private void calculate(){
        if(balance==null||entry==null||exit==null||stop==null||lots==null||contract==null||leverage==null||mc==null||so==null||result==null)return;
        double bal=num(balance,0),en=num(entry,0),ex=num(exit,0),sl=num(stop,0),lot=num(lots,0),size=num(contract,100),lev=dmr?200:num(leverage,500),mcPct=num(mc,50),soPct=num(so,20);
        if(lev<=0)lev=500;if(size<=0)size=100;
        double direction=isBuy?1:-1,units=lot*size,pnl=(ex-en)*units*direction,margin=en*units/lev;
        double risk=Math.max(0,(en-sl)*units*direction),reward=Math.max(0,(ex-en)*units*direction),rr=risk>0?reward/risk:0;
        double equity=bal+pnl,level=margin>0?(equity/margin)*100:0;
        result.setText(money(pnl));result.setTextColor(pnl>=0?GREEN:RED);
        marginResult.setText(money(margin)+"  •  "+tr("آزاد: ","Free: ")+money(bal-margin));
        riskResult.setText(money(risk));rrResult.setText(risk>0?fmt.format(rr)+" R":"—");
        String message=tr("سطح مارجین در خروج: ","Margin level at exit: ")+fmt.format(level)+"%";
        if(lot<=0||en<=0||bal<=0){message=tr("موجودی و مقادیر معتبر معامله را وارد کنید.","Enter a valid balance and trade values.");status.setTextColor(RED);}
        else if(level<=soPct){message+="  •  "+tr("آستانه استاپ اوت رد شده","STOP OUT threshold reached");status.setTextColor(RED);}
        else if(level<=mcPct){message+="  •  "+tr("آستانه مارجین کال رد شده","MARGIN CALL threshold reached");status.setTextColor(RED);}
        else if(margin>bal){message+="  •  "+tr("موجودی برای مارجین تخمینی کافی نیست","Insufficient balance for estimated margin");status.setTextColor(RED);}
        else{message+="  •  "+tr("مارجین تخمینی در محدوده مجاز است","Estimated margin within thresholds");status.setTextColor(GREEN);}
        status.setText(message+"\n"+tr("اهرم فعال: ","Leverage used: ")+"1:"+(int)lev+(dmr?" (DMR)":""));
    }
}
