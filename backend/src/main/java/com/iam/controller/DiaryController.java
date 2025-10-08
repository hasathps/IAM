package com.iam.controller;

import com.iam.dto.DiaryRequest;
import com.iam.dto.DiaryStats;
import com.iam.dto.MessageResponse;
import com.iam.model.DiaryEntry;
import com.iam.security.UserDetailsImpl;
import com.iam.service.DiaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/diary")
public class DiaryController {
    
    @Autowired
    private DiaryService diaryService;
    
    @PostMapping("/entry")
    public ResponseEntity<?> createDiaryEntry(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody DiaryRequest diaryRequest) {
        try {
            DiaryEntry entry = diaryService.createDiaryEntry(userDetails.getId(), diaryRequest);
            return ResponseEntity.ok(entry);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error creating diary entry: " + e.getMessage()));
        }
    }
    
    @GetMapping("/entries")
    public ResponseEntity<?> getAllDiaryEntries(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            List<DiaryEntry> entries = diaryService.getAllDiaryEntries(userDetails.getId());
            return ResponseEntity.ok(entries);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error fetching diary entries: " + e.getMessage()));
        }
    }
    
    @GetMapping("/entry")
    public ResponseEntity<?> getDiaryEntryByDate(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            LocalDate targetDate = date != null ? date : LocalDate.now();
            Optional<DiaryEntry> entry = diaryService.getDiaryEntryByDate(userDetails.getId(), targetDate);
            
            if (entry.isPresent()) {
                return ResponseEntity.ok(entry.get());
            } else {
                return ResponseEntity.ok(null);
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error fetching diary entry: " + e.getMessage()));
        }
    }
    
    @GetMapping("/entries/date")
    public ResponseEntity<?> getDiaryEntriesByDate(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            List<DiaryEntry> entries = diaryService.getDiaryEntriesByDate(userDetails.getId(), date);
            return ResponseEntity.ok(entries);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error fetching diary entries: " + e.getMessage()));
        }
    }
    
    @GetMapping("/entries/range")
    public ResponseEntity<?> getDiaryEntriesByDateRange(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            List<DiaryEntry> entries = diaryService.getDiaryEntriesByDateRange(
                userDetails.getId(), startDate, endDate);
            return ResponseEntity.ok(entries);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error fetching diary entries: " + e.getMessage()));
        }
    }
    
    @PutMapping("/entry/{id}")
    public ResponseEntity<?> updateDiaryEntry(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String id,
            @RequestBody DiaryRequest diaryRequest) {
        try {
            DiaryEntry entry = diaryService.updateDiaryEntry(userDetails.getId(), id, diaryRequest);
            return ResponseEntity.ok(entry);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error updating diary entry: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/entry/{id}")
    public ResponseEntity<?> deleteDiaryEntry(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String id) {
        try {
            diaryService.deleteDiaryEntry(userDetails.getId(), id);
            return ResponseEntity.ok(new MessageResponse("Diary entry deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error deleting diary entry: " + e.getMessage()));
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getDiaryStats(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            DiaryStats stats = diaryService.getDiaryStats(userDetails.getId());
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error fetching diary stats: " + e.getMessage()));
        }
    }
}
