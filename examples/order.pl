menu(Pizza) :-
    json(Pizza, "{
      \"name\": \"Асорти\",
      \"price\": 16.50,
      \"toppings\": [\"mushroom\", \"ham\"]
    }").

% This string is JSON with a syntax error, so the editor should mark it.
bad(Pizza) :-
    json(Pizza, "{ \"price\": }").
