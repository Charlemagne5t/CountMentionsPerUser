import java.util.*;

class Solution {
    public int[] countMentions(int numberOfUsers, List<List<String>> events) {
        events.sort(
                Comparator.comparingInt((List<String> e) -> Integer.parseInt(e.get(1)))
                        .thenComparing((List<String> a, List<String> b) -> {
                            if (a.get(0).equals(b.get(0))) return 0;
                            return a.get(0).equals("OFFLINE") ? -1 : 1;
                        })
        );

        PriorityQueue<Off> offline = new PriorityQueue<>(Comparator.comparingInt(o -> o.until));
        int[] res = new int[numberOfUsers];
        boolean[] on = new boolean[numberOfUsers];
        Arrays.fill(on, true);

        for (List<String> e : events) {
            int timestamp = Integer.parseInt(e.get(1));
            while (!offline.isEmpty() && offline.peek().until <= timestamp) {
                on[offline.poll().id] = true;
            }

            if (e.get(0).equals("OFFLINE")) {
                int userId = Integer.parseInt(e.get(2));
                offline.offer(new Off(userId, timestamp + 60));
                on[userId] = false;
            } else {
                String mentions = e.get(2);
                if (mentions.equals("ALL")) {
                    for (int i = 0; i < numberOfUsers; i++) res[i]++;
                } else if (mentions.equals("HERE")) {
                    for (int i = 0; i < numberOfUsers; i++) if (on[i]) res[i]++;
                } else {
                    for (String s : mentions.split(" ")) {
                        int id = Integer.parseInt(s.substring(2));
                        res[id]++;
                    }
                }
            }
        }

        return res;
    }

    static class Off {
        int id;
        int until;

        Off(int id, int until) {
            this.id = id;
            this.until = until;
        }
    }
}
