package application;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class pathfinder {
	public static class Position{
		int x, y;

		public Position(int x, int y) {
			this.x = x;
			this.y = y;
		}
		
		@Override
		public boolean equals(Object obj) {
			if(this==obj) return true;
			if(obj == null | getClass() != obj.getClass()) return false;
			Position ps = (Position)obj;
			return this.x == ps.x && this.y == ps.y;
		}
		
		@Override
		public int hashCode() {
			return 31*x+y;
		}
	}
	
	public enum Direction {
	    LU(-1, 1),
	    U(0, 1),
	    RU(1, 1),
	    R(1, 0),
	    RD(1, -1),
	    D(0, -1),
	    LD(-1, -1),
	    L(-1, 0),
	    M(0, 0);

	    public final int dx;
	    public final int dy;

	    private Direction(int dx, int dy) {
	        this.dx = dx;
	        this.dy = dy;
	    }
	    
	    public Position toPosition() {
	        return new Position(dx, dy);
	    }
	    
	    public static Direction toDirection(Position pos) {
	    	for(Direction d:values()) {
	    		if(d.toPosition().equals(pos))return d;
	    	}
	    	return null;
	    }
	}
	
	public static class Node{
		public Position pos;
		public int gCost;
		public int hCost;
		
		public Node Parent;
		
		public Node(Position pos) {
			this.pos = pos;
		}
		
		public int fCost() {
			return gCost+hCost;
		}
		
		@Override
		public boolean equals(Object obj) {
			if(this == obj) return true;
			if(getClass()!=obj.getClass()) return false;
			Node nd = (Node)obj;
			return this.pos.equals(nd.pos);
		}
		
		@Override public int hashCode() {
			return pos.hashCode();
		}
	}
	
	public static Direction FindNextStep(Position Start, Position End, mapper.terrainType[][] map){
		Node StartNode = new Node(Start);
		Node targetNode = new Node(End);
		
		List<Node> openList = new ArrayList<>();
		Set<Node> closedList = new HashSet<>();
		
		openList.add(StartNode);
		
		while(!openList.isEmpty()) {
			Node cur = openList.get(0);
			for(int i=1;i<openList.size();i++) {//언젠가 pri?ri/ 아무튼 큐로 바꾸시오
				if(openList.get(i).fCost()<cur.fCost() || (openList.get(i).fCost() == cur.fCost() && openList.get(i).hCost < cur.hCost)) {
					cur = openList.get(i);
				}
			}
			
			openList.remove(cur);
			closedList.add(cur);
			if(cur.equals(targetNode)) {
				Node nextStep = retraceFirstStep(StartNode, cur);
				return Direction.toDirection(new Position(nextStep.pos.x - Start.x, nextStep.pos.y - Start.y));
			}
			
			for(Direction dir : Direction.values()) {
				if(dir == Direction.M) continue;
				Position newPos = new Position(cur.pos.x + dir.dx, cur.pos.y + dir.dy);
				
				if(!isInBounds(map, newPos) || map[newPos.x][newPos.y] != mapper.terrainType.FLOOR) {
					continue;
				}
				
				Node neig = new Node(newPos);
				if(closedList.contains(neig)) continue;
				
				int nmctn = cur.gCost + getDistance(cur, neig);
				
				boolean iio = openList.contains(neig);
				if(nmctn < neig.gCost || !iio) {
					neig.gCost = nmctn;
					neig.hCost = getDistance(neig, targetNode);
					neig.Parent = cur;
					
					if(!iio) {
						openList.add(neig);
					}
					else {
						int idx = 0;
						for(Node nd : openList) {
							if(nd.pos.equals(neig.pos)) {
								openList.set(idx,  neig);
								break;
							}
							idx++;
						}
					}
				}
				
			}
			
		}
		
		return Direction.M;
	}
	
	static Node retraceFirstStep(Node st, Node ed) {
		Node cur = ed;
		while(cur.Parent != null && !cur.Parent.equals(st)) {
			cur = cur.Parent;
		}
		
		return cur;
	}
	
	static int getDistance(Node A, Node B) {
		int dstX = Math.abs(A.pos.x - B.pos.x);
		int dstY = Math.abs(A.pos.y - B.pos.y);
		
		if(dstX > dstY) {
			return 14*dstY + 10*(dstX-dstY);
		}
		return 14*dstX + 10*(dstY-dstX);	
	}
	
	static boolean isInBounds(mapper.terrainType[][] map, Position pos) {
		return pos.x >=0 && pos.x< map.length && pos.y >= 0 && pos.y < map[0].length;
	}
	
	static boolean canMoveDiagonally() {
		return true;
	}
}
