package com.example.session2_ex5.controller;

import com.example.session2_ex5.model.Treasure;
import com.example.session2_ex5.model.WishLog;
import com.example.session2_ex5.exception.GenieException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/genie")
public class GenieController {

    private static final int MAX_WISHES = 3;
    private final AtomicInteger wishCounter = new AtomicInteger(0);

    private final List<Treasure> treasures = new ArrayList<>();
    private final List<WishLog> wishHistory = new ArrayList<>();

    private final AtomicLong treasureIdGenerator = new AtomicLong(1);
    private final String[] wisdomQuotes = {
            "Hạnh phúc không nằm ở việc sở hữu nhiều báu vật, mà ở việc biết đủ.",
            "Kẻ mạnh nhất không phải là kẻ có thể ước vạn điều, mà là kẻ kiểm soát được tâm mình.",
            "Mọi lối đi đúng đắn đều bắt đầu bằng sự nỗ lực chân chính, không phải bằng phép thuật."
    };

    private void checkWishLimit(String wishType, String detail) {
        if (wishCounter.get() >= MAX_WISHES) {
            String errorMsg = "Thần đèn đã kiệt năng lượng! Bạn đã dùng hết tối đa " + MAX_WISHES + " điều ước.";
            wishHistory.add(new WishLog(wishType, detail, "REJECTED", errorMsg));
            throw new GenieException(errorMsg, HttpStatus.FORBIDDEN);
        }
    }


    @PostMapping("/wishes/treasures")
    public ResponseEntity<?> wishForTreasure(@RequestBody Treasure treasure) {
        String detail = (treasure != null) ? "Ước có báu vật: " + treasure.getName() : "Không rõ tên báu vật";

        checkWishLimit("POST_TREASURE", detail);

        if (treasure == null || treasure.getName() == null || treasure.getName().trim().isEmpty()) {
            wishHistory.add(new WishLog("POST_TREASURE", detail, "REJECTED", "Thiếu tên báu vật"));
            throw new GenieException("Tên báu vật không được để trống!", HttpStatus.BAD_REQUEST);
        }

        wishCounter.incrementAndGet();
        treasure.setId(treasureIdGenerator.getAndIncrement());
        treasures.add(treasure);

        String successMsg = "Thần đèn đã ban tặng báu vật " + treasure.getName() + " thành công!";
        wishHistory.add(new WishLog("POST_TREASURE", detail, "SUCCESS", successMsg));

        return new ResponseEntity<>(treasure, HttpStatus.CREATED);
    }


    @PutMapping("/wishes/treasures/{id}")
    public ResponseEntity<?> wishToModifyTreasure(@PathVariable Long id, @RequestBody Treasure updatedDetails) {
        String detail = "Ước sửa báu vật ID: " + id;

        checkWishLimit("PUT_TREASURE", detail);

        Optional<Treasure> treasureOpt = treasures.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst();

        if (treasureOpt.isEmpty()) {
            String errorMsg = "Báu vật mang mã ID " + id + " không tồn tại trong túi của Thần đèn!";
            wishHistory.add(new WishLog("PUT_TREASURE", detail, "REJECTED", errorMsg));
            throw new GenieException(errorMsg, HttpStatus.NOT_FOUND);
        }

        wishCounter.incrementAndGet();
        Treasure target = treasureOpt.get();
        target.setName(updatedDetails.getName());
        target.setPower(updatedDetails.getPower());

        String successMsg = "Vận mệnh báu vật số " + id + " đã được thay đổi!";
        wishHistory.add(new WishLog("PUT_TREASURE", detail, "SUCCESS", successMsg));

        return new ResponseEntity<>(target, HttpStatus.OK);
    }

    @GetMapping("/wishes/wisdom")
    public ResponseEntity<?> wishForWisdom() {
        checkWishLimit("GET_WISDOM", "Ước được ban lời khuyên thông thái");

        wishCounter.incrementAndGet();
        int randomIndex = new Random().nextInt(wisdomQuotes.length);
        String wisdom = wisdomQuotes[randomIndex];

        String successMsg = "Ban tặng lời khuyên thông thái.";
        wishHistory.add(new WishLog("GET_WISDOM", "Ước ban lời khuyên", "SUCCESS", successMsg));

        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("wisdom", wisdom);
        response.put("wishesUsed", wishCounter.get());
        response.put("wishesRemaining", MAX_WISHES - wishCounter.get());

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/history")
    public ResponseEntity<?> getWishHistory() {
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("totalWishesUsed", wishCounter.get());
        response.put("maxLimitAllowed", MAX_WISHES);
        response.put("historyLog", wishHistory);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}