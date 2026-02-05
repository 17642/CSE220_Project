package application;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.HashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class mapper{
    
    public terrainType[][] game_map;
    public  List<entity>[][] entities;

    Random rand;
    Integer seed;
    int enemyCount;

    List<Roomdata> rooms;
    List<RoomConnection> connections;

    public List<MonsterData> cachedAvailableEnemies;
    public List<Integer> cachedMonsterWeights;
    public int cachedTotalMonsterWeight;

    public mapper(){
        this.rand = new Random();
        this.rooms = new ArrayList<>();
        this.connections = new ArrayList<>();
        this.entities = null;
        this.cachedAvailableEnemies = new ArrayList<>();
        this.cachedMonsterWeights = new ArrayList<>();
        this.cachedTotalMonsterWeight = 0;
    }

    public enum terrainType{
        FLOOR,
        WALL,
        WATER;
        
        public char tochar() {
        	if(this==FLOOR) {
        		return ' ';
        	}
        	if(this==WALL) {
        		return '#';
        	}
        	if(this==WATER) {
        		return '~';
        	}
        	return '*';
        }
    }

    public void setSeed(int seed){
        this.seed = seed;
        this.rand = new Random(seed);
    }

    public Integer getSeed(){
        return this.seed;
    }

    public void CreateMap(mapData mapdata){
        int roomcount = 0;
        entities = new List[mapdata.MAP_WIDTH][mapdata.MAP_HEIGHT];
        
        for(int x=0;x<mapdata.MAP_WIDTH;x++) {
        	for(int y=0;y<mapdata.MAP_HEIGHT;y++) {
        		entities[x][y] = new CopyOnWriteArrayList<>();
        	}
        }

        while(roomcount < mapdata.MIN_ROOMS){
            rooms.clear();
            roomcount = CreateRoom(mapdata);
        }
        
        enemyCount = 0;
        
        PrecomputeMonsterPool(mapdata);
        CreatePassage(mapdata);
        CarveRoom(mapdata);
        CreateEnemy(mapdata);
        CreateItem(mapdata);
        SetStartEndPoint(mapdata);
    }

    public void PrecomputeMonsterPool(mapData mapdata) {
        cachedAvailableEnemies.clear();
        cachedMonsterWeights.clear();
        cachedTotalMonsterWeight = 0;

        for(MonsterData mv : mapdata.monster_data) {
            if(GameManager.inst().floorCount >= mv.min_floor && GameManager.inst().floorCount <= mv.max_floor) {
                cachedAvailableEnemies.add(mv);
                cachedMonsterWeights.add(mv.spawn_chance);
                cachedTotalMonsterWeight += mv.spawn_chance;
            }
        }
    }

    int CreateRoom(mapData mapdata){
        
        List<MapNode> bottomNodes = new ArrayList<>();
        MapNode root = new MapNode(0, 0, mapdata.MAP_WIDTH, mapdata.MAP_HEIGHT);
        
        Split(root, mapdata.MIN_ROOM_SIZE, mapdata.MAX_ROOM_SIZE, mapdata.RECURSIVE_COUNT);
        
        root.findBottomNodeDFS(root, bottomNodes);

        int roomCount = 0;

        for(MapNode node : bottomNodes){
            if(node.w >= mapdata.MIN_ROOM_SIZE && node.h >= mapdata.MIN_ROOM_SIZE){
                
                int roomPosX = node.x + rand.nextInt(0, Math.max(1, node.w - mapdata.MIN_ROOM_SIZE));
                int roomPosY = node.y + rand.nextInt(0, Math.max(1, node.h - mapdata.MIN_ROOM_SIZE));

                int roomSizeX = rand.nextInt(mapdata.MIN_ROOM_SIZE, Math.min(node.w - (roomPosX - node.x) + 1, mapdata.MAX_ROOM_SIZE + 1));
                int roomSizeY = rand.nextInt(mapdata.MIN_ROOM_SIZE, Math.min(node.h - (roomPosY - node.y) + 1, mapdata.MAX_ROOM_SIZE + 1));
                
                Roomdata room = new Roomdata(roomPosX, roomPosY, roomSizeX, roomSizeY, Roomdata.RoomType.NORMAL);
                rooms.add(room);

                roomCount++;
            }

            if(roomCount == mapdata.MAX_ROOMS){
                break;
            }
        }

        return roomCount;
    }

    void CreatePassage(mapData mapdata){
        List<RoomConnection> connections = new ArrayList<>();
        HashSet<Roomdata> connectedRooms = new HashSet<>();

        Roomdata startRoom = rooms.get(rand.nextInt(rooms.size()));
        connectedRooms.add(startRoom);

        for(Roomdata room : rooms){
            for(Roomdata room2 : rooms){
                if(room != room2){
                    float weight = (room.x - room2.x)* (room.x - room2.x) + (room.y - room2.y) * (room.y - room2.y);
                    RoomConnection con = new RoomConnection(room, room2, weight);
                    connections.add(con);
                    room.connections.add(con);
                }
            }   
        }

        while(connectedRooms.size() < rooms.size()){
            RoomConnection minConn = new RoomConnection(null, null, Float.MAX_VALUE);
            for(Roomdata room: connectedRooms){
                for(RoomConnection conn: room.connections){
                    Roomdata endNode = conn.endRoom;
                    if(!connectedRooms.contains(endNode)){
                        if(conn.weight < minConn.weight && !connectedRooms.contains(endNode)){
                            minConn = conn;
                        }
                    }
                }
            }
            connectedRooms.add(minConn.endRoom);
            connections.add(minConn);
        }

        for(int i=0;i<mapdata.EXTRA_CONNECTIONS;i++){
            Roomdata RandomStartRoom = rooms.get(rand.nextInt(rooms.size()));
            Roomdata RandomEndRoom = rooms.get(rand.nextInt(rooms.size()));

            RoomConnection RandConnection = new RoomConnection(RandomStartRoom, RandomEndRoom, 0);

            connections.add(RandConnection);
        }

        for(RoomConnection conn : connections){
            this.connections.add(conn);
        }
    }

    void CarveRoom(mapData mapdata){
        game_map = new terrainType[mapdata.MAP_WIDTH][mapdata.MAP_HEIGHT];
        for(int x=0;x<mapdata.MAP_WIDTH;x++){
            for(int y=0;y<mapdata.MAP_HEIGHT;y++){
                game_map[x][y] = terrainType.WALL;
            }
        }

        for(Roomdata room : rooms){
            for(int x=room.x;x<room.x + room.w;x++){
                for(int y=room.y;y<room.y + room.h;y++){
                    game_map[x][y] = terrainType.FLOOR;
                }
            }
        }

        for(RoomConnection conn : connections){
            Roomdata startRoom = conn.startRoom;
            Roomdata endRoom = conn.endRoom;

            int stX=  rand.nextInt(startRoom.x, startRoom.x + startRoom.w);
            int stY=  rand.nextInt(startRoom.y, startRoom.y + startRoom.h);
            int endX=  rand.nextInt(endRoom.x, endRoom.x + endRoom.w);
            int endY=  rand.nextInt(endRoom.y, endRoom.y + endRoom.h);

            boolean isLshape = rand.nextBoolean();

            int currentX = stX;
            int currentY = stY;

            while(currentX != endX || currentY != endY){
                game_map[currentX][currentY] = terrainType.FLOOR;

                if(isLshape){
                    if(currentX != endX){
                        if(currentX < endX){
                            currentX++;
                        }else{
                            currentX--;
                        }
                    }else if(currentY != endY){
                        if(currentY < endY){
                            currentY++;
                        }else{
                            currentY--;
                        }
                    }
                }else{
                    if(currentY != endY){
                        if(currentY < endY){
                            currentY++;
                        }else{
                            currentY--;
                        }
                    }else if(currentX != endX){
                        if(currentX < endX){
                            currentX++;
                        }else{
                            currentX--;
                        }
                    }
                }
            }
        }

    }

    public void CreateEnemy(mapData mapdata){
        if(cachedTotalMonsterWeight == 0) {
            System.out.println("WARNING: Monster Cannot be Spawned at level "+GameManager.inst().floorCount);
            return;
        }

        for(int i=0; i<mapdata.NUM_MONSTERS; i++){
            if(rand.nextFloat() < mapdata.MONSTER_DENSITY){
                Monster target = new Monster();
                int randomMonsterValue = rand.nextInt(0, cachedTotalMonsterWeight);
                
                for(int s=0; s<cachedAvailableEnemies.size(); s++) {
                    randomMonsterValue -= cachedMonsterWeights.get(s);
                    if(randomMonsterValue < 0) {
                        MonsterData selectedData = cachedAvailableEnemies.get(s);
                        target.name = selectedData.target_name;
                        target.level = rand.nextInt(selectedData.min_level, selectedData.max_level);
                        target.maxHealth = GameManager.inst().monsters.get(target.name).base_health + (int)(GameManager.inst().monsters.get(target.name).health_growth*target.level);
                        target.health = target.maxHealth;
                        target.armor = 0;
                        target.attack = GameManager.inst().monsters.get(target.name).base_attack + (int)(GameManager.inst().monsters.get(target.name).attack_growth*target.level);
                        double stv = rand.nextDouble();
                        target.st = stv<0.7?Monster.status.SLEEP:Monster.status.WANDER;
                        target.exp = GameManager.inst().monsters.get(target.name).exp + (int)(GameManager.inst().monsters.get(target.name).exp_growth*target.level);
                        break;
                    }
                }
                if(PutSomething(mapdata, target, null)) enemyCount++;
            }
        }
    }
    
    public pathfinder.Position getRandomRoomPos(){
    	int RandomRoom = rand.nextInt(0,rooms.size());
    	Roomdata rr = rooms.get(RandomRoom);
    	
    	return new pathfinder.Position(rand.nextInt(rr.x, rr.x +rr.w), rand.nextInt(rr.y, rr.y + rr.h));
    }


    public boolean PutSomething(mapData mapdata, entity e, Roomdata playerPos){
        boolean placed = false;
        Roomdata targetRoom = null;
        
        while(!placed){
            targetRoom = rooms.get(rand.nextInt(rooms.size()));
            if(playerPos == null || playerPos != targetRoom){
                placed = true;
            }
        }
        placed = false;
        int attempts = 0;

        while(!placed && attempts < 7){
            int ex = rand.nextInt(targetRoom.x, targetRoom.x + targetRoom.w);
            int ey = rand.nextInt(targetRoom.y, targetRoom.y + targetRoom.h);

            if(entities[ex][ey].isEmpty() && game_map[ex][ey] != terrainType.WALL){
                entities[ex][ey].add(e);
                e.x = ex;
                e.y = ey;
                placed = true;
                return true;
            }
            attempts++;
        }
        
        return false;
    }
    
    

    void CreateItem(mapData mapdata){
    	List<ItemData> availableItem = new ArrayList<>();
    	List<Integer> itemVs = new ArrayList<>(); 
    	int fullV = 0;
    	for(ItemData iv : mapdata.item_data) {
    		if(GameManager.inst().floorCount>=iv.min_floor && GameManager.inst().floorCount<=iv.max_floor) {
    			availableItem.add(iv);
    			itemVs.add(iv.spawn_chance);
    			fullV += iv.spawn_chance;
    		}
    	}
    	
    	if(fullV == 0) return;
    	
        for(int i=0;i<mapdata.NUM_ITEMS;i++){
            if(rand.nextFloat() < mapdata.ITEM_DENSITY){
            	Item target = new Item();
            	int randomItemValue = rand.nextInt(0,fullV);
            	for(int s=0;s<itemVs.size();s++) {
            		randomItemValue -= itemVs.get(s);
            		if(randomItemValue<0) {
            			target.item_name = availableItem.get(s).target_name;
            			break;
            		}
            	}
                PutSomething(mapdata, target, null);
            }
        }
    }

    void SetStartEndPoint(mapData mapdata){
        while(!PutSomething(mapdata, new Stair(), null)); 
        while(!PutSomething(mapdata, new Player(), null)); 
    }

    void Split(MapNode node, int minSize, int maxSize, int recursive){
        if(node == null || recursive <= 0){
            return;
        }

        boolean SplitHorizental= rand.nextBoolean();
        int splitSize = -1;
        
        try {
        	splitSize = SplitHorizental? rand.nextInt(minSize, node.h - minSize) : rand.nextInt(minSize, node.w - minSize);
        }
        catch(Exception e){
        	return;
        }
        if(splitSize>minSize-1){
            if(SplitHorizental){
                node.left = new MapNode(node.x, node.y, node.w, splitSize);
                node.right = new MapNode(node.x, node.y + splitSize, node.w, node.h - splitSize);
            }else{
                node.left = new MapNode(node.x, node.y, splitSize, node.h);
                node.right = new MapNode(node.x + splitSize, node.y, node.w - splitSize, node.h);
            }

            Split(node.left, minSize, maxSize, recursive - 1);
            Split(node.right, minSize, maxSize, recursive - 1);
        }else {
        	return;
        }
    }

    Integer encodeXY(int x, int y, int mapWidth){
        return y * mapWidth + x;
    }

    public List<Integer> decodeXY(int code, int mapWidth){
        int y = code / mapWidth;
        int x = code % mapWidth;
        List<Integer> coords = new ArrayList<>();
        coords.add(x);
        coords.add(y);
        return coords;
    }


}

class MapNode{
    int x;
    int y;

    int w;
    int h;

    public MapNode left;
    public MapNode right;


    public MapNode(int x, int y, int w, int h){
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;

        this.left = null;
        this.right = null;

    }
    

    void findBottomNodeDFS(MapNode node, List<MapNode> bottomNodes){
        
        if(node == null){
            return;
        }
        
        if(node.left == null && node.right == null){
            bottomNodes.add(node);
            return;
        }

        if(node.left != null){
            findBottomNodeDFS(node.left, bottomNodes);
        }

        if(node.right != null){
            findBottomNodeDFS(node.right, bottomNodes);
        }
    }

    List<MapNode> getBottomNodes(){
        List<MapNode> bottomNodes = new ArrayList<>();
        findBottomNodeDFS(this, bottomNodes);
        return bottomNodes;
    }
}

class Roomdata{
    int x, y, w,h;

    List<RoomConnection> connections;

    public enum RoomType{
        NORMAL,
        PASSAGE,
        TREASURE,
        SHOP,
        M_HOUSE,
        HIDDEN
    }

    public RoomType type;
    public Roomdata(int x, int y, int w, int h, RoomType type){
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.type = type;

        this.connections = new ArrayList<>();
    }

    public int size(){
        return w * h;
    }

    public int randomX(Random rand){
        return x + rand.nextInt(w);
    }

    public int randomY(Random rand){
        return y + rand.nextInt(h);
    }

    public int CenterX(){
        return x + w / 2;
    }
}

class RoomConnection{
    Roomdata startRoom;
    Roomdata endRoom;

    float weight;

    public RoomConnection(Roomdata startRoom, Roomdata endRoom, float weight){
        this.startRoom = startRoom;
        this.endRoom = endRoom;
        this.weight = weight;
    }
}