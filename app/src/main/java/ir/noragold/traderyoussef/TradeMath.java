package ir.noragold.traderyoussef;

public final class TradeMath {
    private TradeMath() {}
    public static double parse(String value, double fallback) {
        if (value == null) return fallback;
        String s = value.trim().replace(',', '.').replace("٬", "").replace("٫", ".");
        StringBuilder n = new StringBuilder();
        for (int i=0;i<s.length();i++) {
            char c=s.charAt(i);
            if(c>='۰'&&c<='۹') c=(char)('0'+c-'۰');
            else if(c>='٠'&&c<='٩') c=(char)('0'+c-'٠');
            n.append(c);
        }
        try { return Double.parseDouble(n.toString()); }
        catch(Exception e) { return fallback; }
    }
    public static Result calculate(boolean buy,double balance,double entry,double exit,
            double stop,double lots,double contract,double leverage) {
        double dir=buy?1.0:-1.0, units=Math.max(0,lots)*Math.max(0,contract);
        double pnl=(exit-entry)*units*dir;
        double risk=Math.max(0,(entry-stop)*units*dir);
        double reward=Math.max(0,(exit-entry)*units*dir);
        double rr=risk>0?reward/risk:0;
        double margin=leverage>0?Math.max(0,entry)*units/leverage:0;
        double equity=balance+pnl;
        return new Result(pnl,risk,rr,margin,equity-margin,margin>0?equity/margin*100:0);
    }
    public static final class Result {
        public final double pnl,risk,rr,margin,freeMargin,marginLevel;
        Result(double p,double r,double ratio,double m,double free,double level) {
            pnl=p;risk=r;rr=ratio;margin=m;freeMargin=free;marginLevel=level;
        }
    }
}