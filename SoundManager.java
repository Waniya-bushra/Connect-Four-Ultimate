package controller;
import utils.GameSettings;
import javax.sound.sampled.*;

public class SoundManager {
    private static SoundManager instance;
    private SoundManager(){}
    public static SoundManager getInstance(){ if(instance==null) instance=new SoundManager(); return instance; }

    private void go(Runnable r){ if(!GameSettings.getInstance().isSoundEnabled()) return; new Thread(r).start(); }
    private void emit(byte[] buf,int sr) throws Exception {
        AudioFormat af=new AudioFormat(sr,16,1,true,false);
        DataLine.Info di=new DataLine.Info(SourceDataLine.class,af);
        if(!AudioSystem.isLineSupported(di)) return;
        SourceDataLine l=(SourceDataLine)AudioSystem.getLine(di);
        l.open(af); l.start(); l.write(buf,0,buf.length); l.drain(); l.close();
    }
    private double env(int i,int n,double a,double r){ double t=(double)i/n; if(t<a) return t/a; if(t>1-r) return (1-t)/r; return 1.0; }

    public void playDrop(){
        go(()->{try{
            int sr=44100,n=(int)(sr*0.28); byte[] buf=new byte[n*2];
            for(int i=0;i<n;i++){
                double t=(double)i/sr;
                double f=150*Math.exp(-t*14)+45;
                double s=Math.sin(2*Math.PI*f*t)*0.55+Math.sin(2*Math.PI*f*0.5*t)*0.30+(Math.random()*2-1)*Math.exp(-t*70)*0.25;
                double e=Math.exp(-t*7)*0.95; short v=(short)(s*e*Short.MAX_VALUE);
                buf[2*i]=(byte)(v&0xFF); buf[2*i+1]=(byte)((v>>8)&0xFF);
            } emit(buf,sr);
        }catch(Exception e){}});
    }

    public void playBounce(){
        go(()->{try{
            int sr=44100,n=(int)(sr*0.10); byte[] buf=new byte[n*2];
            for(int i=0;i<n;i++){
                double t=(double)i/sr; double f=220*Math.exp(-t*22)+55;
                double s=Math.sin(2*Math.PI*f*t)+(Math.random()*2-1)*Math.exp(-t*90)*0.18;
                short v=(short)(s*Math.exp(-t*26)*0.52*Short.MAX_VALUE);
                buf[2*i]=(byte)(v&0xFF); buf[2*i+1]=(byte)((v>>8)&0xFF);
            } emit(buf,sr);
        }catch(Exception e){}});
    }

    public void playClick(){
        go(()->{try{
            int sr=44100,n=(int)(sr*0.07); byte[] buf=new byte[n*2];
            for(int i=0;i<n;i++){
                double t=(double)i/sr;
                double s=Math.sin(2*Math.PI*1000*t)*0.5+Math.sin(2*Math.PI*1600*t)*0.3+(Math.random()*2-1)*Math.exp(-t*200)*0.25;
                short v=(short)(s*Math.exp(-t*50)*0.62*Short.MAX_VALUE);
                buf[2*i]=(byte)(v&0xFF); buf[2*i+1]=(byte)((v>>8)&0xFF);
            } emit(buf,sr);
        }catch(Exception e){}});
    }

    public void playInvalid(){
        go(()->{try{
            int sr=44100,n=(int)(sr*0.20); byte[] buf=new byte[n*2];
            for(int i=0;i<n;i++){
                double t=(double)i/sr;
                double s=(Math.sin(2*Math.PI*150*t)>=0?1.0:-1.0)*0.5+(Math.sin(2*Math.PI*145*t)>=0?0.5:-0.5)*0.3;
                double e=env(i,n,0.01,0.15); short v=(short)(s*e*0.62*Short.MAX_VALUE);
                buf[2*i]=(byte)(v&0xFF); buf[2*i+1]=(byte)((v>>8)&0xFF);
            } emit(buf,sr);
        }catch(Exception e){}});
    }

    public void playUndo(){
        go(()->{try{
            int sr=44100,n=(int)(sr*0.16); byte[] buf=new byte[n*2];
            for(int i=0;i<n;i++){
                double t=(double)i/sr,dur=(double)n/sr;
                double f=250+500*(t/dur);
                double s=Math.sin(2*Math.PI*f*t)*0.6+Math.sin(2*Math.PI*f*2*t)*0.2;
                double e=env(i,n,0.01,0.10); short v=(short)(s*e*0.65*Short.MAX_VALUE);
                buf[2*i]=(byte)(v&0xFF); buf[2*i+1]=(byte)((v>>8)&0xFF);
            } emit(buf,sr);
        }catch(Exception e){}});
    }

    public void playHover(){
        go(()->{try{
            int sr=44100,n=(int)(sr*0.04); byte[] buf=new byte[n*2];
            for(int i=0;i<n;i++){
                double t=(double)i/sr; short v=(short)(Math.sin(2*Math.PI*1300*t)*Math.exp(-t*80)*0.18*Short.MAX_VALUE);
                buf[2*i]=(byte)(v&0xFF); buf[2*i+1]=(byte)((v>>8)&0xFF);
            } emit(buf,sr);
        }catch(Exception e){}});
    }

    public void playTimerBeep(){
        go(()->{try{
            int sr=44100,n=(int)(sr*0.10); byte[] buf=new byte[n*2];
            for(int i=0;i<n;i++){
                double t=(double)i/sr;
                double s=Math.sin(2*Math.PI*880*t)*0.7+Math.sin(2*Math.PI*1760*t)*0.2;
                double e=env(i,n,0.01,0.05); short v=(short)(s*e*0.65*Short.MAX_VALUE);
                buf[2*i]=(byte)(v&0xFF); buf[2*i+1]=(byte)((v>>8)&0xFF);
            } emit(buf,sr);
        }catch(Exception e){}});
    }

    private void chord(int sr,float[] freqs,int dur,float vol) throws Exception {
        int n=(int)(sr*dur/1000.0); byte[] buf=new byte[n*2];
        for(int i=0;i<n;i++){
            double s=0; for(float f:freqs) s+=Math.sin(2*Math.PI*f*i/sr); s/=freqs.length;
            s+=Math.sin(2*Math.PI*freqs[0]*2*i/sr)*0.15;
            double e=env(i,n,0.01,0.20); short v=(short)(s*e*vol*Short.MAX_VALUE);
            buf[2*i]=(byte)(v&0xFF); buf[2*i+1]=(byte)((v>>8)&0xFF);
        } emit(buf,sr);
    }

    public void playWin(){
        go(()->{try{
            int sr=44100;
            chord(sr,new float[]{523,659,784},150,0.72f);
            chord(sr,new float[]{659,784,988},150,0.75f);
            chord(sr,new float[]{784,988,1175},180,0.78f);
            chord(sr,new float[]{1047,1319,1568,523},480,0.88f);
        }catch(Exception e){}});
    }

    public void playDraw(){
        go(()->{try{
            int sr=44100;
            chord(sr,new float[]{440},160,0.52f);
            chord(sr,new float[]{370},160,0.50f);
            chord(sr,new float[]{310},280,0.46f);
        }catch(Exception e){}});
    }

    public void playSeriesWin(){
        go(()->{try{
            int sr=44100;
            chord(sr,new float[]{523,659,784},130,0.72f);
            chord(sr,new float[]{659,784,988},130,0.75f);
            chord(sr,new float[]{784,988,1175},130,0.78f);
            chord(sr,new float[]{1047,1319,1568},180,0.82f);
            Thread.sleep(50);
            chord(sr,new float[]{1047,1319,1568,2093,523},700,0.92f);
        }catch(Exception e){}});
    }
}
