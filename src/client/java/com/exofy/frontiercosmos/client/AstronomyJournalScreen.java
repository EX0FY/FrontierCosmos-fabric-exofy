package com.exofy.frontiercosmos.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AstronomyJournalScreen extends Screen {
    private static final int GOLD=0xFFF2C34E, CYAN=0xFF55D8E8, CREAM=0xFFF0E9D7;
    private static final int PANEL=0xE8171918;
    private final Map<String,Integer> progress;
    private final List<Entry> entries=new ArrayList<>();
    private int tab, selected, scroll;
    private record Entry(String id,String name,String category,String description,int tier) {}

    public AstronomyJournalScreen(Map<String,Integer> progress) {
        super(Text.literal("Звёздный журнал"));
        this.progress=new LinkedHashMap<>(progress);
        add("sirius","Сириус","Звезда","Самая яркая звезда ночного неба.",1);
        add("polaris","Полярная звезда","Звезда","Звезда, расположенная почти у северного полюса мира.",1);
        add("betelgeuse","Бетельгейзе","Звезда","Красный сверхгигант в созвездии Ориона.",1);
        add("vega","Вега","Звезда","Яркая голубовато-белая звезда в Лире.",1);
        add("rigel","Ригель","Звезда","Голубой сверхгигант в Орионе.",1);
        add("arcturus","Арктур","Звезда","Оранжевый гигант в созвездии Волопаса.",1);
        add("capella","Капелла","Звезда","Яркая звёздная система в Возничем.",1);
        add("aldebaran","Альдебаран","Звезда","Оранжевый глаз созвездия Тельца.",1);
        add("procyon","Процион","Звезда","Яркая звезда Малого Пса.",1);
        add("altair","Альтаир","Звезда","Быстро вращающаяся звезда в Орле.",1);
        add("deneb","Денеб","Звезда","Яркий сверхгигант в созвездии Лебедя.",1);
        add("spica","Спика","Звезда","Голубовато-белая двойная звезда в Деве.",1);
        add("antares","Антарес","Звезда","Красный сверхгигант в Скорпионе.",1);
        add("pollux","Поллукс","Звезда","Оранжевый гигант в Близнецах.",1);
        add("regulus","Регул","Звезда","Ярчайшая звезда созвездия Льва.",1);
        add("orion","Орион","Созвездие","Охотник, узнаваемый по трём звёздам пояса.",1);
        add("ursa_major","Большая Медведица","Созвездие","Знаменитый ковш северного неба.",1);
        add("cassiopeia","Кассиопея","Созвездие","Созвездие в форме буквы W.",1);
        add("ursa_minor","Малая Медведица","Созвездие","Малый ковш, в котором находится Полярная звезда.",1);
        add("cygnus","Лебедь","Созвездие","Крест, пересекающий полосу Млечного Пути.",1);
        add("lyra","Лира","Созвездие","Небольшое северное созвездие со звездой Вега.",1);
        add("scorpius","Скорпион","Созвездие","Изогнутое созвездие с яркой звездой Антарес.",1);
        add("leo","Лев","Созвездие","Весеннее созвездие, напоминающее льва.",1);
        add("gemini","Близнецы","Созвездие","Созвездие Кастора и Поллукса.",1);
        add("taurus","Телец","Созвездие","Созвездие, отмеченное Гиадами и Плеядами.",1);
        add("mercury","Меркурий","Планета","Самая маленькая и ближайшая к Солнцу планета.",2);
        add("venus","Венера","Планета","Яркий мир, окутанный плотными облаками.",2);
        add("earth","Земля","Планета","Наш голубой дом.",2);
        add("mars","Марс","Планета","Красная планета с древними долинами и пустынями.",2);
        add("jupiter","Юпитер","Планета","Газовый гигант с полосами облаков.",2);
        add("saturn","Сатурн","Планета","Газовый гигант с заметными кольцами.",2);
        add("uranus","Уран","Планета","Ледяной гигант, вращающийся почти на боку.",2);
        add("neptune","Нептун","Планета","Далёкий синий ледяной гигант.",2);
        add("pluto","Плутон","Карликовая планета","Небольшой ледяной мир пояса Койпера.",2);
        add("ceres","Церера","Карликовая планета","Карликовая планета в поясе астероидов.",2);
        add("moon","Луна","Спутник","Естественный спутник Земли с древними кратерами.",2);
        add("io","Ио","Спутник","Вулканический спутник Юпитера.",2);
        add("europa","Европа","Спутник","Ледяной спутник, скрывающий под поверхностью океан.",2);
        add("ganymede","Ганимед","Спутник","Крупнейший естественный спутник Солнечной системы.",2);
        add("callisto","Каллисто","Спутник","Покрытый кратерами спутник Юпитера.",2);
        add("titan","Титан","Спутник","Спутник Сатурна с озёрами жидкого метана.",3);
        add("enceladus","Энцелад","Спутник","Ледяной спутник с выбросами водяного пара.",3);
        add("orion_nebula","Туманность Ориона","Туманность","Область активного рождения новых звёзд.",3);
        add("crab_nebula","Крабовидная туманность","Туманность","Остаток древнего звёздного взрыва.",3);
        add("ring_nebula","Кольцевая туманность","Туманность","Светящаяся оболочка газа вокруг умирающей звезды.",3);
        add("eagle_nebula","Туманность Орёл","Туманность","Область звездообразования с газовыми столпами.",3);
        add("lagoon_nebula","Туманность Лагуна","Туманность","Яркая эмиссионная туманность в Стрельце.",3);
        add("horsehead_nebula","Туманность Конская Голова","Туманность","Тёмное облако на фоне светящегося газа.",3);
        add("helix_nebula","Туманность Улитка","Туманность","Одна из ближайших к Земле планетарных туманностей.",3);
        add("andromeda","Галактика Андромеды","Галактика","Крупная спиральная галактика за пределами Млечного Пути.",3);
        add("triangulum","Галактика Треугольника","Галактика","Спиральная галактика Местной группы.",3);
        add("whirlpool","Галактика Водоворот","Галактика","Спиральная галактика, взаимодействующая со спутником.",3);
        add("sombrero","Галактика Сомбреро","Галактика","Галактика с ярким балджем и тёмной пылевой полосой.",3);
        add("large_magellanic_cloud","Большое Магелланово Облако","Галактика","Галактика-спутник Млечного Пути.",3);
        add("small_magellanic_cloud","Малое Магелланово Облако","Галактика","Карликовая галактика рядом с Млечным Путём.",3);
        add("halley","Комета Галлея","Комета","Периодическая комета, возвращающаяся к Солнцу.",2);
        add("encke","Комета Энке","Комета","Короткопериодическая комета с быстрым обращением.",2);
        add("tempel_tuttle","Темпеля — Туттля","Комета","Комета, связанная с метеорным потоком Леониды.",2);
        add("wandering_star","Блуждающая звезда","Аномалия","Слабый движущийся огонёк, не совпадающий с картами.",3);
        add("silent_signal","Безмолвный сигнал","Аномалия","Повторяющийся рисунок, скрытый среди далёких звёзд.",3);
    }
    private void add(String id,String name,String category,String description,int tier){entries.add(new Entry(id,name,category,description,tier));}
    private int done(){int n=0;for(int v:progress.values())if(v>=100)n++;return n;}
    private List<Entry> visible(){
        List<Entry> out=new ArrayList<>();
        for(Entry e:entries){
            boolean include=tab==0 || (tab==1 && (e.category.contains("Планета")||e.category.equals("Спутник")||e.category.equals("Комета")))
                    || (tab==2 && (e.category.equals("Звезда")||e.category.equals("Созвездие")));
            if(include)out.add(e);
        }
        return out;
    }
    @Override public void render(DrawContext c,int mx,int my,float delta){
        int w=width,h=height,left=24,top=20,right=w-24;
        c.fill(0,0,w,h,0xF5090B10);
        for(int i=0;i<180;i++){int x=(i*97+31)%w,y=(i*53+17)%h;c.fill(x,y,x+1,y+1,(i%7==0)?0xFFB7A7D7:0xFF777D91);}
        int titleW=Math.min(390,w/2);
        c.fill(left,top,left+titleW,top+54,GOLD);
        c.drawText(textRenderer,"ЗВЁЗДНЫЙ ЖУРНАЛ",left+18,top+16,0xFF17130B,false);
        c.fill(left+titleW+8,top,right-370,top+54,0xE51A1207);
        c.drawText(textRenderer,"ОТКРЫТО  "+done()+" / "+entries.size(),left+titleW+22,top+18,GOLD,false);
        String[] tabs={"ПУТЬ","МИРЫ","ЗВЁЗДЫ","⚙"};int tabW=78,tx=right-tabs.length*(tabW+5);
        for(int i=0;i<tabs.length;i++){int x=tx+i*(tabW+5);c.fill(x,top,x+tabW,top+38,tab==i?CREAM:0xFF20231F);c.drawCenteredTextWithShadow(textRenderer,tabs[i],x+tabW/2,top+13,tab==i?0xFF171717:0xFFB8B8A8);}
        c.drawText(textRenderer,"ЦЕЛЬ   Первый свет",left,top+75,CYAN,false);
        int listX=left,listY=top+104,listW=Math.max(210,w/3-30),detailX=listX+listW+22;
        c.fill(listX,listY,listX+listW,h-24,PANEL);
        List<Entry> list=visible();int rows=Math.max(1,(h-listY-50)/31);
        scroll=Math.max(0,Math.min(scroll,Math.max(0,list.size()-rows)));
        if(tab==3){
            c.drawText(textRenderer,"НАСТРОЙКИ ЖУРНАЛА",listX+18,listY+22,CREAM,false);
            c.drawText(textRenderer,"Прогресс сохраняется на сервере.",listX+18,listY+52,CYAN,false);
            c.drawText(textRenderer,"Уровень I — звёзды и созвездия",listX+18,listY+82,CREAM,false);
            c.drawText(textRenderer,"Уровень II — планеты и спутники",listX+18,listY+104,CREAM,false);
            c.drawText(textRenderer,"Уровень III — глубокий космос",listX+18,listY+126,CREAM,false);
            super.render(c,mx,my,delta);return;
        }
        for(int i=scroll;i<Math.min(list.size(),scroll+rows);i++){
            Entry e=list.get(i);int y=listY+12+(i-scroll)*31,p=progress.getOrDefault(e.id,0);
            boolean unlocked=p>0||e.tier==1;
            c.fill(listX+8,y,listX+listW-8,y+26,i==selected?0xFF34382F:0xFF20231F);
            c.fill(listX+8,y,listX+11,y+26,i==selected?GOLD:CYAN);
            c.drawText(textRenderer,unlocked?e.name:"???",listX+19,y+8,unlocked?CREAM:0xFF92958A,false);
            c.drawText(textRenderer,unlocked?p+"%":"ЗАКРЫТО",listX+listW-64,y+8,unlocked?CYAN:0xFF777A70,false);
        }
        Entry e=list.get(Math.max(0,Math.min(selected,list.size()-1)));int p=progress.getOrDefault(e.id,0);
        boolean unlocked=p>0||e.tier==1;int detailW=right-detailX;
        c.fill(detailX,listY,right,h-24,0xEDECE5D3);c.fill(detailX,listY,detailX+5,h-24,GOLD);
        int cardW=Math.min(170,detailW-40),cx=detailX+detailW/2;
        c.fill(cx-cardW/2,listY+22,cx+cardW/2,listY+150,0xFF151713);
        c.drawCenteredTextWithShadow(textRenderer,unlocked?"✦":"▣",cx,listY+68,unlocked?GOLD:0xFF9B9B8F);
        c.drawText(textRenderer,unlocked?e.name:"???",detailX+22,listY+174,0xFF161713,false);
        c.drawText(textRenderer,unlocked?e.category.toUpperCase():"ПОКА НЕДОСТУПНО",detailX+22,listY+196,unlocked?0xFF9A772A:0xFF777A70,false);
        c.fill(detailX+22,listY+224,right-20,listY+225,0xFFB9B3A4);
        String desc=unlocked?e.description:"Сначала исследуйте необходимые объекты с помощью телескопа.";
        int yy=listY+242;for(String line:wrap(desc,Math.max(18,detailW/6))){c.drawText(textRenderer,line,detailX+22,yy,0xFF282923,false);yy+=13;}
        c.drawText(textRenderer,"ИССЛЕДОВАНО  "+p+"%",detailX+22,Math.min(h-50,yy+18),0xFF397E85,false);
        int barY=Math.min(h-31,yy+34);c.fill(detailX+22,barY,right-22,barY+6,0xFFB8B6AA);c.fill(detailX+22,barY,detailX+22+(right-detailX-44)*p/100,barY+6,CYAN);
        super.render(c,mx,my,delta);
    }
    private List<String> wrap(String value,int chars){List<String> out=new ArrayList<>();StringBuilder line=new StringBuilder();for(String word:value.split(" ")){if(line.length()+word.length()+1>chars&&!line.isEmpty()){out.add(line.toString());line.setLength(0);}if(!line.isEmpty())line.append(' ');line.append(word);}if(!line.isEmpty())out.add(line.toString());return out;}
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button!=0)return super.mouseClicked(mx,my,button);
        int top=20,right=width-24,tabW=78,tx=right-4*(tabW+5);
        if(my>=top&&my<=top+38&&mx>=tx){int i=(int)((mx-tx)/(tabW+5));if(i>=0&&i<4){tab=i;selected=0;scroll=0;return true;}}
        if(tab!=3){int listX=24,listY=124,listW=Math.max(210,width/3-30);if(mx>=listX&&mx<=listX+listW&&my>=listY+12){int index=scroll+(int)((my-listY-12)/31);if(index>=0&&index<visible().size()){selected=index;return true;}}}
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseScrolled(double mx,double my,double amount){if(tab!=3){scroll=Math.max(0,Math.min(scroll+(amount>0?-3:3),Math.max(0,visible().size()-1)));}return true;}
    @Override public boolean shouldPause(){return false;}
}
