package ir.noragold.traderyoussef;
import org.junit.Test;
import static org.junit.Assert.*;
public class TradeMathTest {
 @Test public void buyProfitAndRisk() {
  TradeMath.Result r=TradeMath.calculate(true,1000,3720,3721,3718,.01,100,500);
  assertEquals(1,r.pnl,1e-6); assertEquals(2,r.risk,1e-6);
  assertEquals(.5,r.rr,1e-6); assertEquals(.744,r.margin,1e-6);
 }
 @Test public void sellProfitAndRisk() {
  TradeMath.Result r=TradeMath.calculate(false,1000,3720,3719,3722,.01,100,500);
  assertEquals(1,r.pnl,1e-6); assertEquals(2,r.risk,1e-6); assertEquals(.5,r.rr,1e-6);
 }
 @Test public void freeMarginIncludesFloatingPnl() {
  TradeMath.Result r=TradeMath.calculate(true,1000,3720,3721,3718,.01,100,500);
  assertEquals(1000.256,r.freeMargin,1e-6);
  assertEquals((1001.0/.744)*100,r.marginLevel,1e-6);
 }
 @Test public void parsesPersianAndArabicDigits() {
  assertEquals(3720.5,TradeMath.parse("۳۷۲۰٫۵",0),1e-6);
  assertEquals(1234.5,TradeMath.parse("١٢٣٤.٥",0),1e-6);
 }
 @Test public void zeroRiskDoesNotDivideByZero() {
  TradeMath.Result r=TradeMath.calculate(true,1000,3720,3721,3721,.01,100,500);
  assertEquals(0,r.risk,1e-6); assertEquals(0,r.rr,1e-6);
 }
}