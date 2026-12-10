package com.qadam.controller;

import com.qadam.dto.OtherDtos.FavoriteIds;
import com.qadam.dto.OtherDtos.FavoriteRequest;
import com.qadam.dto.OtherDtos.FavoritesResponse;
import com.qadam.entity.FavoriteType;
import com.qadam.security.AuthPrincipal;
import com.qadam.service.FavoriteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favorites;

    public FavoriteController(FavoriteService favorites) {
        this.favorites = favorites;
    }

    @GetMapping
    public FavoritesResponse list(@AuthenticationPrincipal AuthPrincipal me, @RequestParam(defaultValue = "kk") String lang) {
        return favorites.list(me.id(), lang);
    }

    @GetMapping("/ids")
    public FavoriteIds ids(@AuthenticationPrincipal AuthPrincipal me) {
        return favorites.ids(me.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void add(@AuthenticationPrincipal AuthPrincipal me, @Valid @RequestBody FavoriteRequest request) {
        favorites.add(me.id(), request);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal AuthPrincipal me, @RequestParam FavoriteType type, @RequestParam Long refId) {
        favorites.remove(me.id(), type, refId);
    }
}
