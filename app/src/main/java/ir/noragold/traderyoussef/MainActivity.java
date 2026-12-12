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
import android.text.TextWatcher;
import android.text.Editable;
import java.text.DecimalFormat;

public class MainActivity extends Activity {
    private int BG=Color.rgb(8,14,25), PANEL=Color.rgb(19,29,46), GOLD=Color.rgb(225,184,91), WHITE=Color.rgb(241,244,249), MUTED=Color.rgb(155,169,190), GREEN=Color.rgb(67,201,143), RED=Color.rgb(245,100,105), INPUT=Color.rgb(10,18,31), LINE=Color.rgb(42,55,75), INK=Color.rgb(8,14,25);
    private boolean lightTheme=false;
    private EditText balance,entry,exit,stop,lots,contract,leverage,mc,so;
    private TextView pnlValue,riskValue,rrValue,marginValue,freeValue,levelValue,status;
    private LinearLayout tradePage,accountPage;
    private Button tradeTab,accountTab,buy,sell;
    private boolean isBuy=true,dmr=false,isFa=true;
    private final DecimalFormat fmt=new DecimalFormat("#,##0.00");

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        isFa=getPreferences(0).getBoolean("fa",true);
        lightTheme=getPreferences(0).getBoolean("light_theme",false);
        applyPalette();
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(18),dp(12),dp(18),dp(18));root.setBackgroundColor(BG);
        root.setLayoutDirection(isFa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);setContentView(root);

        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setOrientation(LinearLayout.HORIZONTAL);root.addView(header,new LinearLayout.LayoutParams(-1,dp(66)));
        ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.trader_logo);logo.setScaleType(ImageView.ScaleType.FIT_CENTER);header.addView(logo,new LinearLayout.LayoutParams(dp(58),dp(58)));
        LinearLayout brand=new LinearLayout(this);brand.setOrientation(LinearLayout.VERTICAL);brand.setPadding(dp(10),0,0,0);header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView brandName=text("TRADER YOUSSEF",19,GOLD,true);brand.addView(brandName);
        brand.addView(text(tr("ماشین‌حساب حرفه‌ای معاملات","PRO TRADING CALCULATOR"),10,MUTED,false));
        Button theme=smallButton(lightTheme?tr("تیره","DARK"):tr("روشن","LIGHT"));header.addView(theme,new LinearLayout.LayoutParams(dp(70),dp(40)));
        theme.setOnClickListener(v->{lightTheme=!lightTheme;getPreferences(0).edit().putBoolean("light_theme",lightTheme).apply();recreate();});
        Button lang=smallButton(isFa?"EN":"فا");header.addView(lang,new LinearLayout.LayoutParams(dp(48),dp(40)));
        lang.setOnClickListener(v->{isFa=!isFa;getPreferences(0).edit().putBoolean("fa",isFa).apply();recreate();});

        LinearLayout tabs=new LinearLayout(this);tabs.setPadding(dp(4),dp(4),dp(4),dp(4));tabs.setBackground(round(PANEL,14));
        LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,dp(54));tp.setMargins(0,dp(12),0,dp(8));root.addView(tabs,tp);
        tradeTab=button(tr("معامله","TRADE"),true);accountTab=button(tr("حساب و مارجین","ACCOUNT & MARGIN"),false);
        tabs.addView(tradeTab,new LinearLayout.LayoutParams(0,-1,1));tabs.addView(accountTab,new LinearLayout.LayoutParams(0,-1,1));

        FrameLayout host=new FrameLayout(this);root.addView(host,new LinearLayout.LayoutParams(-1,0,1));
        ScrollView tradeScroll=new ScrollView(this);tradeScroll.setFillViewport(true);tradePage=new LinearLayout(this);tradePage.setOrientation(LinearLayout.VERTICAL);tradePage.setPadding(0,0,0,dp(12));tradeScroll.addView(tradePage);host.addView(tradeScroll);
        ScrollView accountScroll=new ScrollView(this);accountScroll.setFillViewport(true);accountPage=new LinearLayout(this);accountPage.setOrientation(LinearLayout.VERTICAL);accountPage.setPadding(0,0,0,dp(12));accountScroll.addView(accountPage);host.addView(accountScroll);

        LinearLayout side=new LinearLayout(this);side.setOrientation(LinearLayout.HORIZONTAL);side.setPadding(dp(4),dp(4),dp(4),dp(4));side.setBackground(round(PANEL,14));tradePage.addView(side);
        buy=button(tr("خرید  BUY","BUY"),true);sell=button(tr("فروش  SELL","SELL"),false);
        side.addView(buy,new LinearLayout.LayoutParams(0,dp(50),1));side.addView(sell,new LinearLayout.LayoutParams(0,dp(50),1));
        buy.setOnClickListener(v->{isBuy=true;styleSide();calculate();});sell.setOnClickListener(v->{isBuy=false;styleSide();calculate();});

        LinearLayout prices=panel(tradePage,tr("اطلاعات معامله","TRADE DETAILS"));
        entry=field(prices,tr("قیمت ورود","ENTRY PRICE"),"");
        exit=field(prices,tr("قیمت خروج / هدف","EXIT / TARGET"),"");
        stop=field(prices,tr("حد ضرر (استاپ)","STOP LOSS"),"");
        lots=field(prices,tr("حجم لات (دستی)","LOT SIZE (MANUAL)"),"0.01");
        TextView quick=text(tr("انتخاب سریع لات","QUICK LOTS"),11,MUTED,true);quick.setPadding(0,dp(12),0,dp(4));prices.addView(quick);
        LinearLayout lotRow=new LinearLayout(this);lotRow.setOrientation(LinearLayout.HORIZONTAL);prices.addView(lotRow);
        String[] lotVals={"0.01","0.02","0.03","0.05","0.10"};
        for(String val:lotVals){Button bt=smallButton(val);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(40),1);lp.setMargins(dp(2),dp(4),dp(2),0);lotRow.addView(bt,lp);bt.setOnClickListener(v->{lots.setText(val);calculate();});}

        LinearLayout results=panel(tradePage,tr("نتیجه معامله","TRADE RESULT"));
        pnlValue=valueRow(results,tr("سود / زیان احتمالی","EST. PROFIT / LOSS"));
        riskValue=valueRow(results,tr("ریسک تا حد ضرر","RISK TO STOP"));
        rrValue=valueRow(results,tr("نسبت ریسک به بازده","RISK / REWARD"));
        status=text(tr("قیمت‌ها و حجم لات را وارد کنید.","Enter prices and lot size."),12,MUTED,true);status.setPadding(0,dp(12),0,dp(4));results.addView(status);
        
        LinearLayout acct=panel(accountPage,tr("موجودی حساب","ACCOUNT BALANCE"));
        balance=field(acct,tr("موجودی حساب (دلار)","ACCOUNT BALANCE (USD)"),"");balance.setHint(tr("موجودی را وارد کنید","Enter your balance"));
        LinearLayout levPanel=panel(accountPage,tr("تنظیمات اهرم","LEVERAGE SETTINGS"));
        leverage=field(levPanel,tr("اهرم پایه (مثلاً 500)","BASE LEVERAGE (e.g. 500)"),"500");
        CheckBox dmrBox=new CheckBox(this);dmrBox.setText(tr("اهرم موقت DMR (1:200)","Temporary DMR leverage (1:200)"));dmrBox.setTextColor(WHITE);dmrBox.setButtonTintList(android.content.res.ColorStateList.valueOf(GOLD));levPanel.addView(dmrBox);
        dmrBox.setOnCheckedChangeListener((v,checked)->{dmr=checked;calculate();});
        contract=field(levPanel,tr("حجم قرارداد (اونس در هر لات)","CONTRACT SIZE (OZ / LOT)"),"100");
        LinearLayout limits=panel(accountPage,tr("حدود مارجین","MARGIN LEVELS"));
        mc=field(limits,tr("مارجین کال (%)","MARGIN CALL (%)"),"50");
        so=field(limits,tr("استاپ اوت (%)","STOP OUT (%)"),"20");
        LinearLayout margin=panel(accountPage,tr("وضعیت مارجین معامله فعلی","CURRENT TRADE MARGIN"));
        marginValue=valueRow(margin,tr("مارجین موردنیاز","REQUIRED MARGIN"));
        freeValue=valueRow(margin,tr("مارجین آزاد تقریبی","EST. FREE MARGIN"));
        levelValue=valueRow(margin,tr("سطح مارجین در قیمت خروج","MARGIN LEVEL AT EXIT"));
        TextView note=text(tr("محاسبه مارجین تخمینی است و ممکن است با مشخصات نماد و شرایط بروکر تفاوت داشته باشد.","Margin is an estimate; broker symbol specifications and conditions may differ."),11,MUTED,false);note.setPadding(0,dp(12),0,dp(4));margin.addView(note);

        tradeTab.setOnClickListener(v->showPage(true));accountTab.setOnClickListener(v->showPage(false));
        showPage(true);
        if(b!=null){restore(b,"balance",balance);restore(b,"entry",entry);restore(b,"exit",exit);restore(b,"stop",stop);restore(b,"lots",lots);restore(b,"contract",contract);restore(b,"leverage",leverage);restore(b,"mc",mc);restore(b,"so",so);isBuy=b.getBoolean("isBuy",true);dmr=b.getBoolean("dmr",false);dmrBox.setChecked(dmr);styleSide();}
        calculate();
    }
    private void applyPalette(){
        if(lightTheme){BG=Color.rgb(246,244,238);PANEL=Color.rgb(255,255,255);GOLD=Color.rgb(169,122,34);WHITE=Color.rgb(34,39,47);MUTED=Color.rgb(105,111,120);INPUT=Color.rgb(247,247,244);LINE=Color.rgb(225,222,214);INK=Color.rgb(255,255,255);}
        else{BG=Color.rgb(12,12,12);PANEL=Color.rgb(27,26,23);GOLD=Color.rgb(218,180,92);WHITE=Color.rgb(245,243,237);MUTED=Color.rgb(171,166,154);INPUT=Color.rgb(17,17,16);LINE=Color.rgb(61,56,45);INK=Color.rgb(16,15,13);}
    }
    private void showPage(boolean trade){tradePage.setVisibility(trade?View.VISIBLE:View.GONE);accountPage.setVisibility(trade?View.GONE:View.VISIBLE);tradeTab.setBackground(round(trade?GOLD:PANEL,12));tradeTab.setTextColor(trade?INK:WHITE);accountTab.setBackground(round(trade?PANEL:GOLD,12));accountTab.setTextColor(trade?WHITE:INK);}
    private String tr(String fa,String en){return isFa?fa:en;}
    private LinearLayout panel(LinearLayout parent,String title){LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(14),dp(12),dp(14),dp(14));box.setBackground(round(PANEL,16));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(10),0,0);parent.addView(box,p);TextView t=text(title,13,GOLD,true);t.setPadding(0,0,0,dp(8));box.addView(t);return box;}
    private EditText field(LinearLayout parent,String label,String value){TextView l=text(label,12,MUTED,false);l.setPadding(0,dp(8),0,dp(4));parent.addView(l);EditText e=new EditText(this);e.setSingleLine(true);e.setText(value);e.setTextColor(WHITE);e.setHintTextColor(MUTED);e.setTextSize(16);e.setSelectAllOnFocus(true);e.setInputType(8194);e.setPadding(dp(12),0,dp(12),0);e.setBackground(round(INPUT,10));parent.addView(e,new LinearLayout.LayoutParams(-1,dp(46)));e.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){}public void afterTextChanged(Editable s){calculate();}});return e;}
    private TextView valueRow(LinearLayout p,String label){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(8),0,dp(8));TextView l=text(label,13,MUTED,false);TextView v=text("—",15,WHITE,true);row.addView(l,new LinearLayout.LayoutParams(0,-2,1));row.addView(v);p.addView(row);View line=new View(this);line.setBackgroundColor(LINE);p.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));return v;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setGravity(isFa?Gravity.RIGHT:Gravity.LEFT);return t;}
    private Button button(String s,boolean active){Button b=new Button(this);b.setText(s);b.setTextSize(13);b.setAllCaps(false);b.setTextColor(active?INK:WHITE);b.setBackground(round(active?GOLD:PANEL,12));return b;}
    private Button smallButton(String s){Button b=new Button(this);b.setText(s);b.setTextSize(11);b.setAllCaps(false);b.setMinWidth(0);b.setPadding(0,0,0,0);b.setTextColor(GOLD);b.setBackground(round(INPUT,9));return b;}
    private void styleSide(){int active=lightTheme?Color.rgb(235,220,184):GOLD;buy.setBackground(round(isBuy?active:PANEL,12));buy.setTextColor(isBuy?INK:WHITE);sell.setBackground(round(isBuy?PANEL:active,12));sell.setTextColor(isBuy?WHITE:INK);}
    private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+0.5f);}
    private double num(EditText e,double fallback){try{return Double.parseDouble(e.getText().toString().trim().replace(",",""));}catch(Exception ex){return fallback;}}
    private String money(double x){return (x<0?"-":"")+"$"+fmt.format(Math.abs(x));}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);save(out,"balance",balance);save(out,"entry",entry);save(out,"exit",exit);save(out,"stop",stop);save(out,"lots",lots);save(out,"contract",contract);save(out,"leverage",leverage);save(out,"mc",mc);save(out,"so",so);out.putBoolean("isBuy",isBuy);out.putBoolean("dmr",dmr);}
    private void save(Bundle b,String k,EditText e){if(e!=null)b.putString(k,e.getText().toString());}
    private void restore(Bundle b,String k,EditText e){if(e!=null&&b.containsKey(k))e.setText(b.getString(k));}
    private void calculate(){
        if(balance==null||entry==null||exit==null||stop==null||lots==null||contract==null||leverage==null||mc==null||so==null||pnlValue==null)return;
        double bal=num(balance,0),en=num(entry,0),ex=num(exit,0),sl=num(stop,0),lot=num(lots,0),size=num(contract,100),lev=dmr?200:num(leverage,500),mcPct=num(mc,50),soPct=num(so,20);
        if(lev<=0)lev=500;if(size<=0)size=100;
        double direction=isBuy?1:-1,units=lot*size,pnl=(ex-en)*units*direction,margin=en*units/lev;
        double risk=Math.max(0,(en-sl)*units*direction),reward=Math.max(0,(ex-en)*units*direction),rr=risk>0?reward/risk:0;
        pnlValue.setText(money(pnl));pnlValue.setTextColor(pnl>=0?GREEN:RED);riskValue.setText(money(risk));rrValue.setText(risk>0?fmt.format(rr)+" R":"—");
        marginValue.setText(money(margin));freeValue.setText(money(bal-margin));
        double equity=bal+pnl,level=margin>0?(equity/margin)*100:0;levelValue.setText(bal>0?fmt.format(level)+"%":"—");
        String msg=tr("برای نمایش وضعیت مارجین، موجودی حساب را در تب حساب وارد کنید.","Enter account balance in the Account tab to view margin status.");
        int color=MUTED;
        if(bal>0&&lot>0&&en>0){msg=tr("اهرم فعال: ","Active leverage: ")+"1:"+((int)lev)+(dmr?" (DMR)":"");color=GREEN;
            if(level<=soPct){msg+="  •  "+tr("هشدار استاپ اوت","STOP OUT WARNING");color=RED;}
            else if(level<=mcPct){msg+="  •  "+tr("هشدار مارجین کال","MARGIN CALL WARNING");color=RED;}
            else if(margin>bal){msg+="  •  "+tr("موجودی برای مارجین کافی نیست","INSUFFICIENT MARGIN");color=RED;}
        }
        status.setText(msg);status.setTextColor(color);
    }
}