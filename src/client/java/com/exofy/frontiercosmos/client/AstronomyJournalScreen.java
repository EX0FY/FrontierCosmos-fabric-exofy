package com.exofy.frontiercosmos.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AstronomyJournalScreen extends Screen {
    private static final int GOLD = 0xFFF2C34E;
    private static final int CYAN = 0xFF55D8E8;
    private static final int PANEL = 0xE8171918;
    private static final int CREAM = 0xFFF0E9D7;
    private final Map<String,Integer> progress;
    private final List<Entry> entries = new ArrayList<>();
    private int tab = 0;
    private int selected = 0;
    private int scroll = 0;

    private record Entry(String id, String name, String category, String description, int tier) {}

    public AstronomyJournalScreen(Map<String,Integer> progress) {
        super(Text.literal("Звёздный журнал"));
        this.progress = new LinkedHashMap<>(progress);
        add("sirius","Сириус","Звезда","Самая яркая звезда ночного неба.",1);
        add("polaris","Полярная звезда","Звезда","Помогает определить направление на север.",1);
        add("betelgeuse","Бетельгейзе","Звезда","Красный сверхгигант в созвездии Ориона.",1);
        add("vega","Вега","Звезда","Яркая голубовато-белая звезда в Лире.",1);
        add("rigel","Ригель","Звезда","Голубой сверхгигант в Орионе.",1);
        add("orion","Орион","Созвездие","Охотник, узнаваемый по трём звёздам пояса.",1);
        add("ursa_major","Большая Медведица","Созвездие","Знаменитый ковш северного неба.",1);
        add("cassiopeia","Кассиопея","Созвездие","Созвездие в форме буквы W.",1);
        add("mercury","Меркурий","Планета","Ближайшая к Солнцу планета.",2);
        add("venus","Венера","Планета","Яркий объект, видимый перед рассветом или после заката.",2);
        add("mars","Марс","Планета","Красноватая планета земной группы.",2);
        add("jupiter","Юпитер","Планета","Крупнейшая планета Солнечной системы.",2);
        add("saturn","Сатурн","Планета","Газовый гигант с заметной системой колец.",2);
        add("moon","Луна","Спутник","Естественный спутник Земли.",2);
        add("halley","Комета Галлея","Комета","Периодическая комета, возвращающаяся во внутреннюю Солнечную систему.",2);
        add("orion_nebula","Туманность Ориона","Туманность","Область активного звездообразования.",3);
        add("andromeda","Галактика Андромеды","Галактика","Ближайшая к Млечному Пути крупная спиральная галактика.",3);
    }
    private void add(String id,String name,String category,String description,int tier) {
        entries.add(new Entry(id,name,category,description,tier));
    }
    private int done() {
        int n=0; for (Integer v:progress.values()) if(v>=100)n++; return n;
    }
    private List<Entry> visible() {
        List<Entry> result=new ArrayList<>();
        for(Entry e:entries) {
            if(tab==0 || (tab==1 && (e.category.equals("Планета")||e.category.equals("Спутник")||e.category.equals("Комета")))
                    || (tab==2 && (e.category.equals("Звезда")||e.category.equals("Созвездие")))) result.add(e);
        }
        return result;
    }
    @Override
    public void render(DrawContext c,int mouseX,int mouseY,float delta) {
        int w=width,h=height;
        c.fill(0,0,w,h,0xF5090B10);
        for(int i=0;i<100;i++){
            int x=(i*97+31)%w, y=(i*53+17)%h;
            c.fill(x,y,x+1,y+1,0xFF777D91);
        }
        int left=24, top=20, right=w-24;
        c.fill(left,top,left+Math.min(440,w/2),top+54,GOLD);
        c.drawText(textRenderer,"ЗВЁЗДНЫЙ ЖУРНАЛ",left+18,top+16,0xFF17130B,false);
        c.fill(left+Math.min(440,w/2)+8,top,right,top+54,0xE51A1207);
        c.drawText(textRenderer,"ЭТАПЫ  "+done()+" / 569",left+Math.min(440,w/2)+24,top+18,GOLD,false);
        String[] tabs={"ПУТЬ","МИРЫ","ЗВЁЗДЫ","⚙"};
        int tabW=82, tx=right-tabs.length*(tabW+5);
        for(int i=0;i<tabs.length;i++){
            int x=tx+i*(tabW+5);
            c.fill(x,top,x+tabW,top+38,tab==i?CREAM:0xFF20231F);
            c.drawCenteredTextWithShadow(textRenderer,tabs[i],x+tabW/2,top+13,tab==i?0xFF171717:0xFFB8B8A8);
        }
        c.drawText(textRenderer,"ЦЕЛЬ   Первый свет",left,top+75,CYAN,false);
        int listX=left,listY=top+104,listW=Math.max(210,w/3-30);
        int detailX=listX+listW+22, detailW=right-detailX;
        c.fill(listX,listY,listX+listW,h-24,PANEL);
        List<Entry> list=visible();
        int rowY=listY+12;
        for(int i=scroll;i<Math.min(list.size(),scroll+Math.max(1,(h-listY-50)/31));i++){
            Entry e=list.get(i); boolean unlocked=e.tier<=1 || progress.getOrDefault(e.id,0)>0;
            int y=rowY+(i-scroll)*31;
            c.fill(listX+8,y,listX+listW-8,y+26,i==selected?0xFF34382F:0xFF20231F);
            c.fill(listX+8,y,listX+11,y+26,i==selected?GOLD:CYAN);
            c.drawText(textRenderer,unlocked?e.name:"???",listX+19,y+8,unlocked?CREAM:0xFF92958A,false);
            int p=progress.getOrDefault(e.id,0);
            c.drawText(textRenderer,unlocked?p+"%":"ЗАКРЫТО",listX+listW-64,y+8,unlocked?CYAN:0xFF777A70,false);
        }
        Entry e=list.isEmpty()?entries.get(0):list.get(Math.max(0,Math.min(selected,list.size()-1)));
        boolean unlocked=e.tier<=1 || progress.getOrDefault(e.id,0)>0;
        c.fill(detailX,listY,right,h-24,0xEDECE5D3);
        c.fill(detailX,listY,detailX+5,h-24,GOLD);
        int cardW=Math.min(170,detailW-40);
        c.fill(detailX+(detailW-cardW)/2,listY+22,detailX+(detailW+cardW)/2,listY+150,0xFF151713);
        c.drawCenteredTextWithShadow(textRenderer,unlocked?"✦":"▣",detailX+detailW/2,listY+68,unlocked?GOLD:0xFF9B9B8F);
        c.drawText(textRenderer,unlocked?e.name:"???",detailX+22,listY+174,0xFF161713,false);
        c.drawText(textRenderer,unlocked?e.category.toUpperCase():"ПОКА НЕДОСТУПНО",detailX+22,listY+196,unlocked?0xFF9A772A:0xFF777A70,false);
        c.fill(detailX+22,listY+224,right-20,listY+225,0xFFB9B3A4);
        String desc=unlocked?e.description:"Сначала исследуйте необходимые объекты с помощью телескопа.";
        int yy=listY+242;
        for(String line:wrap(desc,Math.max(18,detailW/6))){
            c.drawText(textRenderer,line,detailX+22,yy,0xFF282923,false); yy+=13;
        }
        int p=progress.getOrDefault(e.id,0);
        c.drawText(textRenderer,"ИССЛЕДОВАНО  "+p+"%",detailX+22,Math.min(h-50,yy+18),0xFF397E85,false);
        c.fill(detailX+22,Math.min(h-31,yy+34),right-22,Math.min(h-25,yy+40),0xFFB8B6AA);
        c.fill(detailX+22,Math.min(h-31,yy+34),detailX+22+(right-detailX-44)*p/100,Math.min(h-25,yy+40),CYAN);
        super.render(c,mouseX,mouseY,delta);
    }
    private List<String> wrap(String value,int chars){
        List<String> out=new ArrayList<>(); StringBuilder line=new StringBuilder();
        for(String word:value.split(" ")){if(line.length()+word.length()+1>chars&&!line.isEmpty()){out.add(line.toString());line.setLength(0);} if(!line.isEmpty())line.append(' ');line.append(word);}
        if(!line.isEmpty())out.add(line.toString()); return out;
    }
    @Override
    public boolean mouseClicked(double mx,double my,int button){
        if(button!=0)return super.mouseClicked(mx,my,button);
        int top=20,right=width-24,tabW=82,tx=right-4*(tabW+5);
        if(my>=top&&my<=top+38&&mx>=tx){int index=(int)((mx-tx)/(tabW+5));if(index>=0&&index<4){tab=index;selected=0;scroll=0;return true;}}
        int listX=24,listY=124,listW=Math.max(210,width/3-30);
        if(mx>=listX&&mx<=listX+listW&&my>=listY+12){
            int index=scroll+(int)((my-listY-12)/31);
            if(index>=0&&index<visible().size()){selected=index;return true;}
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean shouldPause(){return false;}
}