package com.gameflix.controller;

import com.gameflix.dto.catalog.CatalogResponse;
import com.gameflix.dto.game.GameResponse;
import com.gameflix.model.Game;
import com.gameflix.service.GameService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final GameService gameService;

    public CatalogController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public ResponseEntity<CatalogResponse> getCatalog(@RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "10") int size,
                                                      @RequestParam(defaultValue = "id") String sortBy,
                                                      @RequestParam(defaultValue = "asc") String direction)
    {
        Sort sort = direction.equalsIgnoreCase(Sort.Direction.DESC.name())
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Game> catalog = gameService.getGames(pageable);
        Page<GameResponse> response = catalog.map(GameResponse::from);

        return new ResponseEntity<>(CatalogResponse.from(response), HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<CatalogResponse> searchCatalog(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String rating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size)
    {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("title"));

        Page<Game> search = gameService.searchGames(q, genre, rating, pageable);
        Page<GameResponse> response = search.map(GameResponse::from);

        return new ResponseEntity<>(CatalogResponse.from(response), HttpStatus.OK);
    }
}