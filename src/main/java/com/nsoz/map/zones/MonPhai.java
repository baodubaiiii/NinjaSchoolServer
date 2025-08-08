package com.nsoz.map.zones;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Calendar;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import com.mongodb.lang.Nullable;
import com.nsoz.constants.CMDInputDialog;
import com.nsoz.constants.CMDMenu;
import com.nsoz.constants.ItemName;
import com.nsoz.constants.MapName;
import com.nsoz.constants.NpcName;
import com.nsoz.event.Event;
import com.nsoz.item.Item;
import com.nsoz.item.ItemFactory;
import com.nsoz.map.Map;
import com.nsoz.map.MapManager;
import com.nsoz.model.Char;
import static com.nsoz.model.Char.PK_PHE;
import com.nsoz.model.InputDialog;
import com.nsoz.model.Menu;
import com.nsoz.network.AbsService;
import com.nsoz.network.Message;
import com.nsoz.server.Config;
import com.nsoz.server.Events;
import com.nsoz.server.GlobalService;
import com.nsoz.server.ServerManager;
import com.nsoz.thiendia.Ranking;
import com.nsoz.thiendia.ThienDiaData;
import com.nsoz.thiendia.ThienDiaManager;
import com.nsoz.util.Log;
import com.nsoz.util.NinjaUtils;
import java.util.Timer;
import java.util.TimerTask;
import lombok.Getter;

public class MonPhai extends Zone {

    public static final int WHITE = 1;
    public static final int BLACK = 2;

    protected ReadWriteLock lock;
    public boolean opened;
    private int countDown;
    public boolean invited;
    public boolean started;
    public boolean finished;
    public String whiteName;
    public String blackName;
    public List<String> whiteMemberNames;
    public List<String> blackMemberNames;
    private List<Player> players;
    public List<String> results;
    private boolean canExit = false;

    public ArrayList<String> nameWhiteInvite;
    public ArrayList<String> nameBlackInvite;
    public boolean isTeamate;

    private Timer activityTimer;
    private int phaseCount = 0;
    private final int MAX_PHASES = 3;
    private final int PHASE_DURATION = 90; 
    private static final int MAX_PLAYERS = 16;
    private final int FINAL_ROUND_DURATION = 600; 
    private boolean isFinalRound = false;

    private final int WAITING_LOBBY_Y = 384; 
    private final int PK_STAGE_Y = 288;     
    private static MonPhai instance; 

    private static final int ACTIVITY_START_HOUR = 20;
    private static final int ACTIVITY_START_MINUTE = 55;
    private static final int WAITING_TIME_MINUTES = 1;

    private final int RESPAWN_DELAY = 3000;
    private final int MAX_SCORE_BONUS = 10; 

    private static final int PHASE_DURATION_SECONDS = 90; 
    private static final int INVISIBILITY_DURATION_MS = 3000; 
    private static final int FINAL_ROUND_PLAYERS = 16; 

    public MonPhai(int id, Map map) {
        super(id, map.tilemap, map);
        this.lock = new ReentrantReadWriteLock();
        this.countDown = 0;
        whiteMemberNames = new ArrayList<>();
        blackMemberNames = new ArrayList<>();
        this.players = new ArrayList<>();
        this.results = new ArrayList<>();
        this.nameWhiteInvite = new ArrayList<>();
        this.nameBlackInvite = new ArrayList<>();
        MonPhai.instance = this;
        canExit = false; 
    }

    public static MonPhai getInstance() {
        return instance;
    }

    public void startActivityAtTime(int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1); 
        }
        Timer autoEndTimer = new Timer();
        autoEndTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (players.isEmpty()) {
                    instance.notify("Không có người tham gia trong 12 giờ. Sự kiện tự động kết thúc.");
                    reset();
                }
            }
        }, 12 * 60 * 60 * 1000L);
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                instance.globalNotify("Hoạt động đã mở, hãy tham gia tại NPC để vào sảnh chờ.");
                opened = true;
                movePlayersToWaitingLobby();
                setTimeMap(WAITING_TIME_MINUTES * 600); 

                Timer preliminaryTimer = new Timer();
                preliminaryTimer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        if (players.size() <= MAX_PLAYERS) {
                            instance.globalNotify("Số lượng người chơi dưới 16, vào thẳng vòng 1/16.");
                            startFinalRound();
                        } else {
                            instance.globalNotify("Bắt đầu vòng loại. Tất cả người chơi vào map thi đấu.");
                            movePlayersToBattleMap();
                            startPreliminaryRound();
                        }
                        opened = false;
                    }
                }, WAITING_TIME_MINUTES * 60 * 1000); 
            }
        }, calendar.getTime());
    }
    
    public void startActivityUsingConfigTime() {
        startActivityAtTime(ACTIVITY_START_HOUR, ACTIVITY_START_MINUTE);
    }
    
    public void endNow(){
        outAllPlayers();
        reset();
    }
    
    public void startActivityNow() {
        instance.globalNotify("Hoạt động đã mở, hãy tham gia tại NPC để vào sảnh chờ.");
        opened = true;
        movePlayersToWaitingLobby();
        setTimeMap(WAITING_TIME_MINUTES * 60);
        notifyCountdownToPlayers();

        Timer autoEndTimer = new Timer();
        autoEndTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (players.isEmpty()) {
                    instance.notify("Không có người tham gia trong 12 giờ. Sự kiện tự động kết thúc.");
                    reset();
                }
            }
        }, 12 * 60 * 60 * 1000L);

        Timer preliminaryTimer = new Timer();
        preliminaryTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (players.size() <= MAX_PLAYERS) {
                    instance.globalNotify("Số lượng người chơi dưới 16, vào thẳng vòng 1/16.");
                    startFinalRound();
                } else {
                    instance.globalNotify("Bắt đầu vòng loại. Tất cả người chơi vào map thi đấu.");
                    movePlayersToBattleMap();
                    startPreliminaryRound();
                }
                opened = false;
            }
        }, WAITING_TIME_MINUTES * 60 * 1000);
    }

    private void notifyCountdownToPlayers() {
        lock.readLock().lock();
        try {
            for (Player player : players) {
                player.player.getService().sendTimeInMap(countDown); 
            }
        } finally {
            lock.readLock().unlock();
        }
    }

    public void invite() {
        invited = true;
        for (String name : whiteMemberNames) {
            addPlayer(name, MonPhai.WHITE);
        }
        for (String name : blackMemberNames) {
            addPlayer(name, MonPhai.BLACK);
        }
        setTimeMap(120);
        String message = String.format(
                "Trận thi đấu giữa %s và %s sẽ bắt đầu sau ít phút nữa",
                whiteName.toUpperCase(), blackName.toUpperCase());
        notify(message);
    }

    public void start() {
        if (players.isEmpty()) {
            reset();
            getService().serverMessage("Trận đấu đã bị hủy vì các đội thi đấu không có mặt");
            return;
        }
        started = true;
        String message = String.format(
                "Trận thi đấu giữa %s và %s chính thức bắt đầu, hãy cùng đón xem ai sẽ là đội chiến thắng",
                whiteName.toUpperCase(), blackName.toUpperCase());
        notify(message);
        globalNotify(message);
        for (Player player : players) {
            player.join();
        }
        setTimeMap(600);
        for (Char _char : this.getChars()) {
            showPlayerList(_char);
        }
    }

    public void finish() {
        finished = true;
        setTimeMap(30);
    }

    public void cancel() {
        reset();
        getService().serverMessage("Trận đấu đã bị hủy vì một số lý do nhất định");
    }
    
    public void outAllPlayers() {
        for (Player player : players) {
            player.out();
        }
    }

    public void reset() {
        lock.writeLock().lock();
        try {
            invited = false;
            started = false;
            finished = false;
            opened = false;
            whiteName = "";
            blackName = "";
            players.clear();           
            whiteMemberNames.clear();  
            blackMemberNames.clear();    
            results.clear();             
            nameWhiteInvite.clear();    
            nameBlackInvite.clear();    
            isTeamate = false;
            canExit = true;
            phaseCount = 0;
            isFinalRound = false;
            if (activityTimer != null) {
                activityTimer.cancel();
                activityTimer = null;
            }
            setTimeMap(600); 
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean isTeamAllDead(int faction) {
        lock.readLock().lock();
        try {
            for (Player player : players) {
                if (player.faction == faction && !player.isDead()) {
                    return false;
                }
            }
        } finally {
            lock.readLock().unlock();
        }
        return true;
    }

    private void globalNotify(String message) {
        GlobalService.getInstance().chat("Thi Đấu Môn Phái", message);
    }

    private void notify(String message) {
        getService().serverMessage(message);
    }

    public void setTimeMap(int t) {
        countDown = t;
        lock.readLock().lock();
        try {
            for (Player player : players) {
                player.player.getService().sendTimeInMap(countDown);
            }
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public boolean isCanMove(@Nullable Char _char, short x, short y) {
        if (isFightingPlayer(_char)) {
            if (started && (y > 288 || y < 191)) {
                return false;
            }
        } else {
            if (y <= 288) {
                return false;
            }
        }
        return true;
    }

    public void addPlayer(String name, int faction) {
        if (!opened) {
            return;
        }
        Char _char = ServerManager.findCharByName(name);
        if (_char != null && !isFightingPlayer(_char)) {
            Player player = new Player(_char, faction);
            lock.writeLock().lock();
            try {
                players.add(player);
            } finally {
                lock.writeLock().unlock();
            }

            int randPointX = NinjaUtils.nextInt(70, 650);
            _char.setXY((short) randPointX, (short) WAITING_LOBBY_Y);
            _char.changeMap(MapName.MON_PHAI);
            addChar(_char); 
            String text = "Xin chào " + Char.setNameVip(_char.name)
                    + "!\nBạn đã tham gia vào sảnh chờ. Trận đấu sẽ bắt đầu sớm, hãy chuẩn bị!";
            _char.getService().showAlert("Thi Đấu Môn Phái", text);
        } 
    }

    @Override
    public void update() {
        lock.readLock().lock();
        try {
            if (countDown > 0) {
                countDown--;
                notifyCountdownToPlayers();
            }
            if (started && !finished) {
                List<Player> activePlayers = players.stream()
                    .filter(player -> {
                        boolean isPkDosat = player.player.getTypePk() == Char.PK_DOSAT;
                        return isPkDosat;
                    })
                    .toList();
                if (activePlayers.size() == 2) {
                    Player player1 = activePlayers.get(0);
                    Player player2 = activePlayers.get(1);
                    if (player1.isDead() || player2.isDead()) {
                        finished = true;
                        Player winner = player1.isDead() ? player2 : player1;
                        Player loser = player1.isDead() ? player1 : player2;
                        String message = String.format("Chúc Mừng người chơi %s đã chiến thắng %s!", winner.player.name, loser.player.name);
                        notify(message);
                        globalNotify(message);
                        setTimeMap(5);

                        Timer resetTimer = new Timer();
                        resetTimer.schedule(new TimerTask() {
                            @Override
                            public void run() {
                                if (loser.isDead()) {
                                    loser.player.wakeUpFromDead();
                                }
                                resetPlayerState(loser);
                                resetPlayerState(winner);

                                players.remove(loser);
                                if (players.size() == 1) { 
                                    instance.notify(String.format("🎉 Nhà vô địch là: %s", winner.player.name));
                                    results.clear();
                                    results.add("Người chiến thắng chung cuộc: " + winner.player.name);

                                    setTimeMap(5);
                                    Timer endTimer = new Timer();
                                    endTimer.schedule(new TimerTask() {
                                        @Override
                                        public void run() {
                                            instance.notify("🏁 Sự kiện đã kết thúc.");
                                            outAllPlayers();
                                            reset();
                                        }
                                    }, 5000);
                                }
                            }
                        }, 5000); 
                    }
                }
            }
            if (invited && countDown <= 0) {
                start();
            }
        } finally {
            lock.readLock().unlock();
        }
        super.update();
    }
    
    @Override
    public void out(Char p) {
        if (!canExit) {
            getService().serverMessage("Bạn không được phép rời khỏi map khi hoạt động chưa kết thúc!");
            return;
        }
        lock.writeLock().lock();
        try {
            if (p.zone != this) {
                return;
            }
            Player player = players.stream().filter(pl -> pl.player.id == p.id).findFirst().orElse(null);
            if (player != null) {
                players.remove(player);
            } 
            removeChar(p);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void loadMap(Char p) {
        synchronized (players) {
            for (Player player : players) {
                Char other = player.player;
                try {
                    if (p != other) {
                        p.getService().playerAdd(other); 
                        other.getService().playerAdd(p);
                    }
                    if (other.mount[4] != null) {
                        p.getService().loadMount(p,other);
                    }
                    if (other.coat > 0) {
                        p.getService().loadCoat(other);
                    }
                    if (other.glove > 0) {
                        p.getService().loadGlove(other);
                    }
                    if (other.mobMe != null) {
                        p.getService().loadPet(other);
                    }
                    if (other.fashion[10] != null && other.honor > 0) {
                        p.getService().loadHonor(other);
                    }
                    if (other.mobBijuu != null) {
                        p.getService().onBijuuInfo(p,other);
                        p.getService().onChangeBijuu(other.id, other.mobBijuu);
                    }
                } catch (Exception e) {
                    Log.info("Error loading player info for " + other.name + ": " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }

    public void startActivity() {
        activityTimer = new Timer();
        Calendar startTime = Calendar.getInstance();
        startTime.set(Calendar.HOUR_OF_DAY, 20);
        startTime.set(Calendar.MINUTE, 55);
        startTime.set(Calendar.SECOND, 0);

        activityTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                invitePlayersToLobby();
            }
        }, startTime.getTime());

        activityTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (players.size() <= MAX_PLAYERS) {
                    MonPhai.this.notify("Số lượng người chơi dưới 16, vào thẳng vòng 1/16.");
                    startFinalRound();
                } else {
                    MonPhai.this.notify("Bắt đầu vòng loại, chia đội ngẫu nhiên.");
                    startPreliminaryRound();
                }
            }
        }, startTime.getTimeInMillis() + 5 * 60 * 1000);
    }

    private void invitePlayersToLobby() {
        invited = true;
        notify("Hoạt động đã mở, hãy tham gia tại NPC để vào sảnh chờ.");
    }

    public void startPreliminaryRound() {
        notify("Bắt đầu vòng loại. Mỗi giai đoạn 90 giây. (3 giai đoạn)");
        setTimeMap(PHASE_DURATION_SECONDS);
        setIndividualPKState();
        startPhase(1);
    }

    private void setIndividualPKState() {
        lock.writeLock().lock();
        try {
            for (Player player : players) {
                player.player.setTypePk(PK_PHE);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void startPhase(int phaseNumber) {
        notify(String.format("Giai đoạn %d bắt đầu. Thời gian: %d giây.", phaseNumber, PHASE_DURATION_SECONDS));
        setTimeMap(PHASE_DURATION_SECONDS);
        Timer phaseTimer = new Timer();
        phaseTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                reviveAllPlayers();
                if (phaseNumber < MAX_PHASES) {
                    startPhase(phaseNumber + 1);
                } else {
                    chooseTop16ForKnockout();
                }
            }
        }, PHASE_DURATION_SECONDS * 1000);
    }
    
    private void chooseTop16ForKnockout() {
        List<Player> qualified = new ArrayList<>(players);
        Collections.sort(qualified, (p1, p2) -> Integer.compare(p2.player.getScore(), p1.player.getScore()));
        if (qualified.size() > FINAL_ROUND_PLAYERS) {
            qualified = qualified.subList(0, FINAL_ROUND_PLAYERS);
        }
        players = new ArrayList<>(qualified);
        instance.notify("Vòng loại preliminary kết thúc. Top 16 người chơi được chọn cho vòng knockout.");
        startFinalRound();
    }
    
    private void endPhase(int phaseNumber) {
        if (phaseNumber < MAX_PHASES) {
            reviveAllPlayers();
            startPhase(phaseNumber + 1);
        } else {
            notify("Kết thúc vòng loại. Chia lại đội hình.");
            randomizeTeams();
            setTeamPKState();
            startFinalRound();
        }
    }

    private void reviveAllPlayers() {
        lock.writeLock().lock();
        try {
            for (Player player : players) {
                if (player.isDead()) {
                    resetPlayerState(player);
                    Log.info("Revive & reset: " + player.player.name);
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void randomizeTeams() {
        lock.writeLock().lock();
        try {
            List<Player> shuffledPlayers = new ArrayList<>(players);
            Collections.shuffle(shuffledPlayers);
            int half = shuffledPlayers.size() / 2;

            whiteMemberNames.clear();
            blackMemberNames.clear();
            for (int i = 0; i < shuffledPlayers.size(); i++) {
                Player player = shuffledPlayers.get(i);
                if (i < half) {
                    whiteMemberNames.add(player.player.name);
                    player.faction = WHITE;
                } else {
                    blackMemberNames.add(player.player.name);
                    player.faction = BLACK;
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void setTeamPKState() {
        lock.writeLock().lock();
        try {
            for (Player player : players) {
                player.player.setTypePk(player.faction == WHITE ? Char.PK_PHE1 : Char.PK_PHE2);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void startFinalRound() {
        setTimeMap(30);
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                proceedToKnockoutRounds();
            }
        }, 30000);
    }

    private void proceedToKnockoutRounds() {
        if (players.size() < 2) {
            notify("Không đủ người chơi để bắt đầu vòng knockout. Sự kiện kết thúc.");
            reset();
            return;
        }
        if (players.size() == 2) {
            notify("Chỉ có 2 người chơi, chuyển thẳng đến vòng chung kết.");
            Player player1 = players.get(0);
            Player player2 = players.get(1);
            handleMatch(player1, player2); 
            return;
        }
        notify("Bắt đầu vòng knockout trực tiếp 1 vs 1.");
        List<Player> bracket = new ArrayList<>(players); 
        while (bracket.size() > 1) {
            List<Player> nextRound = new ArrayList<>();
            for (int i = 0; i < bracket.size(); i += 2) {
                if (i + 1 < bracket.size()) {
                    Player p1 = bracket.get(i);
                    Player p2 = bracket.get(i + 1);
                    Player winner = determineWinner(p1, p2);
                    instance.notify(String.format("Trận đấu: %s vs %s => Người thắng: %s", 
                            p1.player.name, p2.player.name, winner.player.name));
                    nextRound.add(winner);
                } else {
                    nextRound.add(bracket.get(i));
                    instance.notify(String.format("Người chơi %s tự động vào vòng tiếp theo.", 
                            bracket.get(i).player.name));
                }
            }
            bracket = nextRound;
        }
        if (bracket.size() == 1) {
            Player champion = bracket.get(0);
            instance.notify(String.format("Người chiến thắng chung cuộc: %s", champion.player.name));
            setTimeMap(60);
            Timer endTimer = new Timer();
            endTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    instance.notify("Sự kiện đã kết thúc.");
                    outAllPlayers();
                    reset();
                }
            }, 60000);
        }
    }

    private void setMatchPKState(Player player1, Player player2) {
        lock.writeLock().lock();
        try {
            player1.player.setTypePk(Char.PK_DOSAT);
            player2.player.setTypePk(Char.PK_DOSAT);

            player1.player.setXY((short) 260, (short) PK_STAGE_Y); 
            player2.player.setXY((short) 510, (short) PK_STAGE_Y); 
            
            player1.player.getService().resetPoint();
            player2.player.getService().resetPoint();
            
            player1.player.setNonCombatState(30);
            player2.player.setNonCombatState(30);
            
            player1.player.zone.getService().changePk(player1.player);
            player2.player.zone.getService().changePk(player2.player);
            
            getService().teleport(player1.player);
            getService().teleport(player2.player);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void resetPlayerState(Player player) {
        player.player.setTypePk(Char.PK_NORMAL);
        player.player.getService().resetPoint();
        player.player.setXY((short) NinjaUtils.nextInt(70, 650), (short) WAITING_LOBBY_Y);
        getService().teleport(player.player);
    }
 
    private void handleMatch(Player player1, Player player2) {
        try {
            notify(String.format("Cặp đấu: %s vs %s", player1.player.name, player2.player.name));
            setMatchPKState(player1, player2);
            started = true;
            finished = false;
            canExit = false;
            setTimeMap(FINAL_ROUND_DURATION / 2);
            Timer matchTimer = new Timer();
            matchTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    Player winner = determineWinner(player1, player2);
                    Player loser = (winner == player1 ? player2 : player1);
                    instance.notify(String.format("Người chơi %s đã chiến thắng %s!", winner.player.name, loser.player.name));
                    setTimeMap(5);
                    Timer resetTimer = new Timer();
                    resetTimer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            if (loser.isDead()) {
                                loser.player.wakeUpFromDead();
                            }
                            resetPlayerState(player1);
                            resetPlayerState(player2);
                            removePlayer(loser.player);
                            if (players.size() == 2) {
                                instance.notify(String.format("Người chiến thắng chung cuộc: %s", winner.player.name));
                                setTimeMap(60);
                                Timer endTimer = new Timer();
                                endTimer.schedule(new TimerTask() {
                                    @Override
                                    public void run() {
                                        instance.notify("Sự kiện đã kết thúc.");
                                        outAllPlayers();
                                        reset();
                                    }
                                }, 60000);
                            } else {
                                finished = false;
                            }
                        }
                    }, 5000);
                }
            }, (FINAL_ROUND_DURATION / 2) * 1000);
        } catch (Exception e) {
            Log.error("Error in handleMatch: " + e.getMessage());
            e.printStackTrace();
        }
        super.update();
    }
    
    private Player determineWinner(Player player1, Player player2) {
        if (player1.player.getScore() > player2.player.getScore()) {
            player1.player.setWinner(true);
            return player1;
        } else if (player2.player.getScore() > player1.player.getScore()) {
            player2.player.setWinner(true);
            return player2;
        } else {
            Player winner = (Math.random() < 0.5) ? player1 : player2;
            winner.player.setWinner(true);
            return winner;
        }
    }

    private List<Player> getWinners(List<Player> playersList) {
        List<Player> winners = new ArrayList<>();
        for (Player player : playersList) {
            if (player.player.isWinner()) {
                winners.add(player);
            }
        }
        return winners;
    }
    
    public void showMenu(Char _charz) {
        ArrayList<Menu> menus = _charz.menus;
        menus.clear();

        menus.add(new Menu(CMDMenu.EXECUTE, "Nhận Thưởng", () -> {
            if (results.isEmpty()) {
                _charz.getService().showAlert("Nhận Thưởng", "Chưa có thông tin người vô địch.");
            } else {
                String firstResult = results.get(0);
                String prefix = "Người chiến thắng chung cuộc: ";
                if (firstResult.startsWith(prefix)) {
                    String championName = firstResult.substring(prefix.length()).trim();
                    if (_charz.name.equals(championName)) {
                        Item itm = ItemFactory.getInstance().newItem(1153 + _charz.classId);
                        itm.isLock = true;
                        _charz.addItemToBag(itm);

                        Item newItem = ItemFactory.getInstance().newItem(ItemName.HOA_THACH);
                        newItem.isLock = true;
                        _charz.addItemToBag(newItem);
                        results.remove(0);
                        _charz.getService().showAlert("Nhận Thưởng", "Chúc mừng! Bạn đã nhận được phần thưởng của nhà vô địch.");
                    } else {
                        _charz.getService().showAlert("Nhận Thưởng", "Chỉ người chiến thắng chung cuộc mới nhận được phần thưởng.");
                    }
                } else {
                    _charz.getService().showAlert("Nhận Thưởng", "Chưa có thông tin xác định người vô địch.");
                }
            }
        }));

        menus.add(new Menu(CMDMenu.EXECUTE, "DS thi đấu", () -> {
            showPlayerList(_charz);
        }));

        menus.add(new Menu(CMDMenu.EXECUTE, "Kết quả", () -> {
            StringBuilder sb = new StringBuilder();
            for (int i = results.size() - 1; i >= 0; i--) {
                sb.append(results.get(i)).append("\n");
            }
            _charz.getService().showAlert("Kết Quả", sb.toString());
        }));

        menus.add(new Menu(CMDMenu.EXECUTE, "Rời khỏi nơi này", () -> {
            if (!canExit) {
                _charz.getService().showAlert("Chú ý", "Bạn không được phép rời khỏi map khi hoạt động chưa kết thúc!");
            } else {
                short[] xy = NinjaUtils.getXY(_charz.mapBeforeEnterPB);
                _charz.setXY(xy[0], xy[1]);
                _charz.changeMap(_charz.mapBeforeEnterPB);
            }
        }));
        _charz.getService().openUIMenu();
    }
    
    public void addScore(Char killer, Char victim) {
        lock.writeLock().lock();
        try {
            Player killerPlayer = players.stream()
                    .filter(p -> p.player.id == killer.id)
                    .findFirst()
                    .orElse(null);
            Player victimPlayer = players.stream()
                    .filter(p -> p.player.id == victim.id)
                    .findFirst()
                    .orElse(null);
            if (killerPlayer != null && victimPlayer != null) {
                int bonus = Math.min(victimPlayer.player.getScore() / 2, MAX_SCORE_BONUS);
                int scoreIncrease = 1 + bonus;
                killerPlayer.player.addScore(scoreIncrease);
                killerPlayer.player.getService().serverMessage("Bạn nhận được " + scoreIncrease + " điểm từ việc tiêu diệt " + victim.name);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void movePlayersToBattleMap() {
        lock.writeLock().lock();
        try {
            for (Player player : players) {
                player.player.setXY((short) NinjaUtils.nextInt(70, 650), (short) WAITING_LOBBY_Y);
                player.player.changeMap(MapName.MON_PHAI);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void movePlayersToWaitingLobby() {
        lock.writeLock().lock();
        try {
            for (Player player : players) {
                int randPointX = NinjaUtils.nextInt(70, 650);
                player.player.setXY((short) randPointX, (short) WAITING_LOBBY_Y);
                player.player.changeMap(MapName.MON_PHAI);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public int getFactionByName(String name) {
        if (whiteMemberNames.contains(name)) {
            return WHITE;
        } else if (blackMemberNames.contains(name)) {
            return BLACK;
        }
        if (whiteMemberNames.size() <= blackMemberNames.size()) {
            whiteMemberNames.add(name);
            return WHITE;
        } else {
            blackMemberNames.add(name);
            return BLACK;
        }
    }

    private boolean isFightingPlayer(Char p) {
        lock.readLock().lock();
        try {
            boolean isFighting = players.stream().anyMatch(player -> player.player.id == p.id);
            return isFighting;
        } finally {
            lock.readLock().unlock();
        }
    }

    public void removePlayer(Char _char) {
        lock.writeLock().lock();
        try {
            boolean removed = players.removeIf(player -> player.player.id == _char.id);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void showPlayerList(Char _char) {
        StringBuilder sb = new StringBuilder();
        if (invited) {
            sb.append(">>> ").append(whiteName).append(" <<<\n");
            for (String name : whiteMemberNames) {
                sb.append("- ").append(name).append("\n");
            }
            sb.append("______________\n\n");
            sb.append(">>> ").append(blackName).append(" <<<\n");
            for (String name : blackMemberNames) {
                sb.append("- ").append(name).append("\n");
            }
        } else if (started) {
            sb.append("Danh sách cặp đấu hiện tại:\n");
            for (int i = 0; i < players.size(); i += 2) {
                String player1 = players.get(i).player.name;
                String player2 = (i + 1 < players.size() ? players.get(i + 1).player.name : "Chưa có đối thủ");
                sb.append(player1).append(" vs ").append(player2).append("\n");
            }
        } else {
            sb.append("Chưa có trận đấu nào được sắp xếp.");
        }
        _char.getService().showAlert("Danh sách thi đấu", sb.toString());
    }

    class Player {
        public Char player;
        public int faction;
        
        public Player(Char _char, int faction) {
            this.player = _char;
            this.faction = faction;
        }

        public void join() {
            player.setNonCombatState(60);
            player.zone.getService().changePk(player);
            player.setTypePk(this.faction == WHITE ? Char.PK_PHE1 : Char.PK_PHE2);
            getService().teleport(player);
            player.getService().resetPoint();
            player.setXY((short) NinjaUtils.nextInt(70, 650), (short) WAITING_LOBBY_Y);
        }

        public void out() {
            if (isAttendance()) {
                int randPointX = NinjaUtils.nextInt(70, 650);
                player.setXY((short) randPointX, (short) 384);
                player.getService().resetPoint();
                getService().teleport(player);
                player.setTypePk(Char.PK_NORMAL);
            }
        }

        protected boolean isDead() {
            return player.isDead;
        }

        protected boolean isAttendance() {
            return !player.isDead && player.isHuman;
        }
    }
}
