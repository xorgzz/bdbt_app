-- 200 sztucznych rekordów; uruchom po database.sql na pustych tabelach

-- Kraje (5)
INSERT INTO Kraje (nr_kraju, nazwa_kraju, kod_iso) VALUES (1, 'Polska', 'POL');
INSERT INTO Kraje (nr_kraju, nazwa_kraju, kod_iso) VALUES (2, 'Słowacja', 'SVK');
INSERT INTO Kraje (nr_kraju, nazwa_kraju, kod_iso) VALUES (3, 'Austria', 'AUT');
INSERT INTO Kraje (nr_kraju, nazwa_kraju, kod_iso) VALUES (4, 'Włochy', 'ITA');
INSERT INTO Kraje (nr_kraju, nazwa_kraju, kod_iso) VALUES (5, 'Szwajcaria', 'CHE');

-- Pasma_gorskie (6)
INSERT INTO Pasma_gorskie (nr_pasma, nazwa_pasma) VALUES (1, 'Tatry');
INSERT INTO Pasma_gorskie (nr_pasma, nazwa_pasma) VALUES (2, 'Beskidy');
INSERT INTO Pasma_gorskie (nr_pasma, nazwa_pasma) VALUES (3, 'Karkonosze');
INSERT INTO Pasma_gorskie (nr_pasma, nazwa_pasma) VALUES (4, 'Alpy Wschodnie');
INSERT INTO Pasma_gorskie (nr_pasma, nazwa_pasma) VALUES (5, 'Dolomity');
INSERT INTO Pasma_gorskie (nr_pasma, nazwa_pasma) VALUES (6, 'Alpy Zachodnie');

-- Lokalizacje (10)
INSERT INTO Lokalizacje (nr_lokalizacji, dolina_lub_rejon, gmina_lub_miejscowosc, szerokosc_geogr, dlugosc_geogr) VALUES (1, 'Dolina Pięciu Stawów', 'Zakopane', 49.2132, 20.0493);
INSERT INTO Lokalizacje (nr_lokalizacji, dolina_lub_rejon, gmina_lub_miejscowosc, szerokosc_geogr, dlugosc_geogr) VALUES (2, 'Dolina Gąsienicowa', 'Zakopane', 49.2434, 20.007);
INSERT INTO Lokalizacje (nr_lokalizacji, dolina_lub_rejon, gmina_lub_miejscowosc, szerokosc_geogr, dlugosc_geogr) VALUES (3, 'Dolina Chochołowska', 'Kościelisko', 49.2361, 19.7876);
INSERT INTO Lokalizacje (nr_lokalizacji, dolina_lub_rejon, gmina_lub_miejscowosc, szerokosc_geogr, dlugosc_geogr) VALUES (4, 'Rybi Potok', 'Bukowina Tatrzańska', 49.2015, 20.0712);
INSERT INTO Lokalizacje (nr_lokalizacji, dolina_lub_rejon, gmina_lub_miejscowosc, szerokosc_geogr, dlugosc_geogr) VALUES (5, 'Dolina Kościeliska', 'Kościelisko', 49.229, 19.865);
INSERT INTO Lokalizacje (nr_lokalizacji, dolina_lub_rejon, gmina_lub_miejscowosc, szerokosc_geogr, dlugosc_geogr) VALUES (6, 'Rejon Babiej Góry', 'Zawoja', 49.5872, 19.548);
INSERT INTO Lokalizacje (nr_lokalizacji, dolina_lub_rejon, gmina_lub_miejscowosc, szerokosc_geogr, dlugosc_geogr) VALUES (7, 'Kocioł Małego Stawu', 'Karpacz', 50.748, 15.702);
INSERT INTO Lokalizacje (nr_lokalizacji, dolina_lub_rejon, gmina_lub_miejscowosc, szerokosc_geogr, dlugosc_geogr) VALUES (8, 'Hala Szrenicka', 'Szklarska Poręba', 50.795, 15.52);
INSERT INTO Lokalizacje (nr_lokalizacji, dolina_lub_rejon, gmina_lub_miejscowosc, szerokosc_geogr, dlugosc_geogr) VALUES (9, 'Mengusowska Dolina', 'Štrbské Pleso', 49.174, 20.075);
INSERT INTO Lokalizacje (nr_lokalizacji, dolina_lub_rejon, gmina_lub_miejscowosc, szerokosc_geogr, dlugosc_geogr) VALUES (10, 'Dolina Ötztal', 'Sölden', 46.966, 11.007);

-- Uzytkownicy (27)
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (1, 'Anna_T', 'Anna_T@klub.local', '+48120000001', 'Anna', 'Testowa', 'K', '01f1cb72f08631bb247699037b43aaff462aeef0a1daa5acf2ab1a3bddeea5d1');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (2, 'Jan_P', 'Jan_P@klub.local', '+48120000002', 'Jan', 'Przykładny', 'M', 'a4101522cba49f3e51005ac939125e81bac05a20c5fa4a82e43f6a2959b3581a');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (3, 'Maria_F', 'Maria_F@klub.local', '+48120000003', 'Maria', 'Fikcyjna', 'K', '95408fee0256b6c793765dfbac55bd19debfcc3c66bd3d09f016990d61656bb0');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (4, 'Piotr_D', 'Piotr_D@klub.local', '+48120000004', 'Piotr', 'Demowy', 'M', 'e97ff269ba74e00a747b3973d8d5668c8531f3c88b8d2dbadff8390de504750e');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (5, 'Zofia_P', 'Zofia_P@klub.local', '+48120000005', 'Zofia', 'Próbna', 'K', '881f0f97c7ad7b4406cebc1e9e990046b5412324bd4719f0c0941dd3d71b7bea');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (6, 'Tomasz_T', 'Tomasz_T@klub.local', '+48120000006', 'Tomasz', 'Testowy', 'M', '8cbf79086adc71a8d10f6b8955a46d36a2247c35269829bb0c771e9f46bba81e');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (7, 'Julia_P', 'Julia_P@klub.local', '+48120000007', 'Julia', 'Przykładna', 'K', '939820ee23776d615df178d02619f94e8784cad790aebe203a4956649768d1b2');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (8, 'Kacper_F', 'Kacper_F@klub.local', '+48120000008', 'Kacper', 'Fikcyjny', 'M', '03477f5486cd681b3f5d77f825a777ce530b8f4bc2764917469ebf740265743a');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (9, 'Natalia_D', 'Natalia_D@klub.local', '+48120000009', 'Natalia', 'Demowa', 'K', '06b452c5f95b94381bb6021bda8d08a0fbbb167ebd7fead5046f028b89eb5c6d');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (10, 'Michał_P', 'Michał_P@klub.local', '+48120000010', 'Michał', 'Próbny', 'M', '6eebd1520962064608ac7aa29e98ca08ee214f2e0996a6835b4d03c3f8770fea');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (11, 'Anna_T0', 'Anna_T0@klub.local', '+48120000011', 'Anna', 'Testowa', 'K', 'd88cdad4e9c5352a0ef2ee38434e89a3bf68608cb3d30734ed19135b20d85d40');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (12, 'Jan_P0', 'Jan_P0@klub.local', '+48120000012', 'Jan', 'Przykładny', 'M', '1b559c5f440e8028f9d80fb57d550e19210a197fdc708f9328c7e3b0b492c8fc');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (13, 'Maria_F0', 'Maria_F0@klub.local', '+48120000013', 'Maria', 'Fikcyjna', 'K', 'f2786a6e4795e8c6d3632da094564bccade2f50592daf39890f6e9a8e9a4040d');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (14, 'Piotr_D0', 'Piotr_D0@klub.local', '+48120000014', 'Piotr', 'Demowy', 'M', 'f45a2b7f58640f8be85e8d99e3d2f91c6a383be29b276fd259ea8aeef37be7ca');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (15, 'Zofia_P0', 'Zofia_P0@klub.local', '+48120000015', 'Zofia', 'Próbna', 'K', '47940034b1871bb6b418f6f4424b515425bb85d5b96162f6ab19f9b9eef22bc4');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (16, 'Tomasz_T0', 'Tomasz_T0@klub.local', '+48120000016', 'Tomasz', 'Testowy', 'M', 'b595127cb5d24bd336e55d7bc61d5f55eda2f06d43bcb6b6867b0c3218515d44');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (17, 'Julia_P0', 'Julia_P0@klub.local', '+48120000017', 'Julia', 'Przykładna', 'K', '8000be9a62154213f71e3fae9baf9f6a8b213226dd2e5f93ee64466eff993471');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (18, 'Kacper_F0', 'Kacper_F0@klub.local', '+48120000018', 'Kacper', 'Fikcyjny', 'M', 'da98305cc0a2a0c9f3a6fe9de9bd9732e38a0c71c67b55c1de950e2af7606a6d');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (19, 'Natalia_D0', 'Natalia_D0@klub.local', '+48120000019', 'Natalia', 'Demowa', 'K', '04fb553fce7e003c112f99bbfbad9970cf545ff99d6d317dc6775f39560fcd71');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (20, 'Michał_P0', 'Michał_P0@klub.local', '+48120000020', 'Michał', 'Próbny', 'M', '73eb551c2fa8fe9acdf250a3b1b9b53d668f07e19b718b7f2b9dc1804f8eab47');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (21, 'Anna_T1', 'Anna_T1@klub.local', '+48120000021', 'Anna', 'Testowa', 'K', 'bbc1b31e97b2fc446fa3372a3d9a7e8badc1d862eba6c81cd8779a5ce3e412fc');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (22, 'Jan_P1', 'Jan_P1@klub.local', '+48120000022', 'Jan', 'Przykładny', 'M', '3061393b73b81fbfe9fbe174113197872c1eb3b627c33ad01d27515bf2e7b6d0');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (23, 'Maria_F1', 'Maria_F1@klub.local', '+48120000023', 'Maria', 'Fikcyjna', 'K', '6c971c43a6d505a5d9d284f9b91962c96eedd014a46e988ab001565e9d6afef6');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (24, 'Piotr_D1', 'Piotr_D1@klub.local', '+48120000024', 'Piotr', 'Demowy', 'M', '94e1c3be04038d3c2a9e5b539955c45d942c27d4b6f50b2a11c454c2a881b868');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla) VALUES (25, 'Zofia_P1', 'Zofia_P1@klub.local', '+48120000025', 'Zofia', 'Próbna', 'K', 'd769eb8c1aff3acba38e7b489ee7578f37de919a2b29776706f073c8f5ba08ad');
-- Konta do logowania (hasło: pass, BCrypt)
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla, rola) VALUES (26, 'admin', 'admin@klub.local', '+48120000026', 'Admin', 'Systemowy', 'M', '$2a$10$Obassrbip604L5UY2eexbuhww7ZXkLfMTlTEooWVmHwKGFQdvKoyi', 'ADMIN');
INSERT INTO Uzytkownicy (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla, rola) VALUES (27, 'pawel', 'pawel@klub.local', '+48120000027', 'Paweł', 'Wspinacz', 'M', '$2a$10$QXrxhc/SDtHyPu050WJk4esprExtK8yKMbHaL09Aa5M.85LLNc/UC', 'USER');

-- Przewodnicy (5)
INSERT INTO Przewodnicy (nr_uzytkownika, nr_licencji, data_waznosci_licencji, jezyki_obce) VALUES (1, 'TEST-LIC-0001', DATE '2027-09-28', 'niemiecki, angielski');
INSERT INTO Przewodnicy (nr_uzytkownika, nr_licencji, data_waznosci_licencji, jezyki_obce) VALUES (2, 'TEST-LIC-0002', DATE '2027-12-27', 'angielski, słowacki');
INSERT INTO Przewodnicy (nr_uzytkownika, nr_licencji, data_waznosci_licencji, jezyki_obce) VALUES (3, 'TEST-LIC-0003', DATE '2028-03-26', 'włoski');
INSERT INTO Przewodnicy (nr_uzytkownika, nr_licencji, data_waznosci_licencji, jezyki_obce) VALUES (4, 'TEST-LIC-0004', DATE '2028-06-24', 'angielski');
INSERT INTO Przewodnicy (nr_uzytkownika, nr_licencji, data_waznosci_licencji, jezyki_obce) VALUES (5, 'TEST-LIC-0005', DATE '2028-09-22', 'angielski');

-- Wspinacze (16)
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (6, 'nowicjusz', 'NNW-TEST-00006', 'średni');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (7, 'nowicjusz', 'NNW-TEST-00007', 'zaawansowany');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (8, 'turysta', NULL, 'początkujący');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (9, 'nowicjusz', 'NNW-TEST-00009', 'średni');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (10, 'alpinista', 'NNW-TEST-00010', 'początkujący');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (11, 'turysta', 'NNW-TEST-00011', 'początkujący');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (12, 'alpinista', NULL, 'początkujący');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (13, 'nowicjusz', 'NNW-TEST-00013', 'początkujący');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (14, 'nowicjusz', 'NNW-TEST-00014', 'zaawansowany');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (15, 'alpinista', 'NNW-TEST-00015', 'początkujący');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (16, 'turysta', NULL, 'początkujący');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (17, 'turysta', 'NNW-TEST-00017', 'średni');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (18, 'alpinista', 'NNW-TEST-00018', 'początkujący');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (19, 'nowicjusz', 'NNW-TEST-00019', 'zaawansowany');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (20, 'taternik', NULL, 'zaawansowany');
INSERT INTO Wspinacze (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania) VALUES (27, 'nowicjusz', 'NNW-PAWEL-001', 'średni');

-- Srodki_Transportu (4)
INSERT INTO Srodki_Transportu (nr_transportu, nazwa_transportu) VALUES (1, 'Autokar');
INSERT INTO Srodki_Transportu (nr_transportu, nazwa_transportu) VALUES (2, 'Bus');
INSERT INTO Srodki_Transportu (nr_transportu, nazwa_transportu) VALUES (3, 'Pociąg');
INSERT INTO Srodki_Transportu (nr_transportu, nazwa_transportu) VALUES (4, 'Samochód');

-- Szczyty (15)
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (1, 'Rysy', 'trudna', 2499, 1, 1);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (2, 'Giewont', 'średnia', 1894, 1, 1);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (3, 'Kasprowy Wierch', 'średnia', 1987, 1, 1);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (4, 'Świnica', 'średnia', 2301, 1, 1);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (5, 'Gerlach', 'trudna', 2655, 2, 1);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (6, 'Krywań', 'trudna', 2495, 2, 1);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (7, 'Babia Góra', 'łatwa', 1723, 1, 2);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (8, 'Pilsko', 'łatwa', 1557, 1, 2);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (9, 'Śnieżka', 'łatwa', 1603, 1, 3);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (10, 'Szrenica', 'łatwa', 1362, 1, 3);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (11, 'Grossglockner', 'trudna', 3798, 3, 4);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (12, 'Wildspitze', 'trudna', 3768, 3, 4);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (13, 'Marmolada', 'trudna', 3343, 4, 5);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (14, 'Matterhorn', 'trudna', 4478, 5, 6);
INSERT INTO Szczyty (nr_szczytu, nazwa, trudnosc, wysokosc_m, Kraje_nr_kraju, Pasma_gorskie_nr_pasma) VALUES (15, 'Dufourspitze', 'trudna', 4634, 5, 6);

-- Trasy (10)
INSERT INTO Trasy (nr_trasy, nazwa_szlaku, dlugosc_km, czas_przejscia_min) VALUES (1, 'Szlak testowy niebieski 1', 7, 203);
INSERT INTO Trasy (nr_trasy, nazwa_szlaku, dlugosc_km, czas_przejscia_min) VALUES (2, 'Szlak testowy niebieski 2', 15, 315);
INSERT INTO Trasy (nr_trasy, nazwa_szlaku, dlugosc_km, czas_przejscia_min) VALUES (3, 'Szlak testowy czerwony 3', 22, 440);
INSERT INTO Trasy (nr_trasy, nazwa_szlaku, dlugosc_km, czas_przejscia_min) VALUES (4, 'Szlak testowy niebieski 4', 19, 570);
INSERT INTO Trasy (nr_trasy, nazwa_szlaku, dlugosc_km, czas_przejscia_min) VALUES (5, 'Szlak testowy żółty 5', 14, 378);
INSERT INTO Trasy (nr_trasy, nazwa_szlaku, dlugosc_km, czas_przejscia_min) VALUES (6, 'Szlak testowy żółty 6', 15, 360);
INSERT INTO Trasy (nr_trasy, nazwa_szlaku, dlugosc_km, czas_przejscia_min) VALUES (7, 'Szlak testowy niebieski 7', 9, 207);
INSERT INTO Trasy (nr_trasy, nazwa_szlaku, dlugosc_km, czas_przejscia_min) VALUES (8, 'Szlak testowy czerwony 8', 22, 528);
INSERT INTO Trasy (nr_trasy, nazwa_szlaku, dlugosc_km, czas_przejscia_min) VALUES (9, 'Szlak testowy żółty 9', 14, 378);
INSERT INTO Trasy (nr_trasy, nazwa_szlaku, dlugosc_km, czas_przejscia_min) VALUES (10, 'Szlak testowy zielony 10', 6, 126);

-- Schroniska (8)
INSERT INTO Schroniska (nr_schroniska, nazwa, czy_jedzenie, opis, liczba_miejsc, Lokalizacja_nr_lokalizacji) VALUES (1, 'Schronisko testowe nr 1', 'N', 'Sztuczny opis schroniska do testów.', 41, 1);
INSERT INTO Schroniska (nr_schroniska, nazwa, czy_jedzenie, opis, liczba_miejsc, Lokalizacja_nr_lokalizacji) VALUES (2, 'Schronisko testowe nr 2', 'T', 'Sztuczny opis schroniska do testów.', 39, 2);
INSERT INTO Schroniska (nr_schroniska, nazwa, czy_jedzenie, opis, liczba_miejsc, Lokalizacja_nr_lokalizacji) VALUES (3, 'Schronisko testowe nr 3', 'N', 'Sztuczny opis schroniska do testów.', 73, 3);
INSERT INTO Schroniska (nr_schroniska, nazwa, czy_jedzenie, opis, liczba_miejsc, Lokalizacja_nr_lokalizacji) VALUES (4, 'Schronisko testowe nr 4', 'T', 'Sztuczny opis schroniska do testów.', 105, 4);
INSERT INTO Schroniska (nr_schroniska, nazwa, czy_jedzenie, opis, liczba_miejsc, Lokalizacja_nr_lokalizacji) VALUES (5, 'Schronisko testowe nr 5', 'T', 'Sztuczny opis schroniska do testów.', 117, 5);
INSERT INTO Schroniska (nr_schroniska, nazwa, czy_jedzenie, opis, liczba_miejsc, Lokalizacja_nr_lokalizacji) VALUES (6, 'Schronisko testowe nr 6', 'T', 'Sztuczny opis schroniska do testów.', 63, 6);
INSERT INTO Schroniska (nr_schroniska, nazwa, czy_jedzenie, opis, liczba_miejsc, Lokalizacja_nr_lokalizacji) VALUES (7, 'Schronisko testowe nr 7', 'T', 'Sztuczny opis schroniska do testów.', 96, 7);
INSERT INTO Schroniska (nr_schroniska, nazwa, czy_jedzenie, opis, liczba_miejsc, Lokalizacja_nr_lokalizacji) VALUES (8, 'Schronisko testowe nr 8', 'N', 'Sztuczny opis schroniska do testów.', 94, 8);

-- Schroniska_tras (12)
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (1, 8, 3.6, 1);
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (1, 1, 7.72, 2);
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (2, 8, 3.16, 1);
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (2, 6, 3.3, 2);
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (3, 5, 3.12, 1);
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (4, 8, 2.21, 1);
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (5, 7, 3.72, 1);
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (6, 6, 1.56, 1);
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (7, 8, 2.39, 1);
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (8, 2, 2.73, 1);
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (9, 4, 3.42, 1);
INSERT INTO Schroniska_tras (Trasa_nr_trasy, Schronisko_nr_schroniska, odleglosc_od_startu_km, kolejnosc_na_trasie) VALUES (10, 3, 3.35, 1);

-- Szczyty_tras (15)
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (1, 7, 1, 'T');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (1, 15, 2, 'N');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (2, 15, 1, 'T');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (2, 14, 2, 'N');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (3, 8, 1, 'T');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (3, 2, 2, 'N');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (4, 3, 1, 'T');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (4, 8, 2, 'N');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (5, 7, 1, 'T');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (5, 9, 2, 'N');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (6, 5, 1, 'T');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (7, 15, 1, 'T');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (8, 3, 1, 'T');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (9, 14, 1, 'T');
INSERT INTO Szczyty_tras (Trasa_nr_trasy, Szczyt_nr_szczytu, kolejnosc_na_trasie, czy_punkt_glowny) VALUES (10, 7, 1, 'T');

-- Wyjazdy (8)
INSERT INTO Wyjazdy (nr_wyjazdu, nazwa, cel_podrozy, opis, poziom_trudnosci, data_rozpoczenia, data_zakonczenia, cena, Przewodnik_nr_uzytkownika, Srodki_Transportu_nr_transport) VALUES (1, 'Wyprawa testowa 1', 'Rysy', 'Sztuczny opis wyjazdu do testów.', 'trudna', DATE '2027-02-09', DATE '2027-02-12', 2500, 1, 4);
INSERT INTO Wyjazdy (nr_wyjazdu, nazwa, cel_podrozy, opis, poziom_trudnosci, data_rozpoczenia, data_zakonczenia, cena, Przewodnik_nr_uzytkownika, Srodki_Transportu_nr_transport) VALUES (2, 'Wyprawa testowa 2', 'Giewont', 'Sztuczny opis wyjazdu do testów.', 'średnia', DATE '2027-03-11', DATE '2027-03-15', 1000, 2, 2);
INSERT INTO Wyjazdy (nr_wyjazdu, nazwa, cel_podrozy, opis, poziom_trudnosci, data_rozpoczenia, data_zakonczenia, cena, Przewodnik_nr_uzytkownika, Srodki_Transportu_nr_transport) VALUES (3, 'Wyprawa testowa 3', 'Kasprowy Wierch', 'Sztuczny opis wyjazdu do testów.', 'łatwa', DATE '2027-04-10', DATE '2027-04-12', 700, 3, 2);
INSERT INTO Wyjazdy (nr_wyjazdu, nazwa, cel_podrozy, opis, poziom_trudnosci, data_rozpoczenia, data_zakonczenia, cena, Przewodnik_nr_uzytkownika, Srodki_Transportu_nr_transport) VALUES (4, 'Wyprawa testowa 4', 'Świnica', 'Sztuczny opis wyjazdu do testów.', 'trudna', DATE '2027-05-10', DATE '2027-05-12', 300, 4, 4);
INSERT INTO Wyjazdy (nr_wyjazdu, nazwa, cel_podrozy, opis, poziom_trudnosci, data_rozpoczenia, data_zakonczenia, cena, Przewodnik_nr_uzytkownika, Srodki_Transportu_nr_transport) VALUES (5, 'Wyprawa testowa 5', 'Gerlach', 'Sztuczny opis wyjazdu do testów.', 'trudna', DATE '2027-06-09', DATE '2027-06-11', 1100, 5, 3);
INSERT INTO Wyjazdy (nr_wyjazdu, nazwa, cel_podrozy, opis, poziom_trudnosci, data_rozpoczenia, data_zakonczenia, cena, Przewodnik_nr_uzytkownika, Srodki_Transportu_nr_transport) VALUES (6, 'Wyprawa testowa 6', 'Krywań', 'Sztuczny opis wyjazdu do testów.', 'łatwa', DATE '2027-07-09', DATE '2027-07-11', 1600, 1, 3);
INSERT INTO Wyjazdy (nr_wyjazdu, nazwa, cel_podrozy, opis, poziom_trudnosci, data_rozpoczenia, data_zakonczenia, cena, Przewodnik_nr_uzytkownika, Srodki_Transportu_nr_transport) VALUES (7, 'Wyprawa testowa 7', 'Babia Góra', 'Sztuczny opis wyjazdu do testów.', 'trudna', DATE '2027-08-08', DATE '2027-08-13', 1300, 2, 2);
INSERT INTO Wyjazdy (nr_wyjazdu, nazwa, cel_podrozy, opis, poziom_trudnosci, data_rozpoczenia, data_zakonczenia, cena, Przewodnik_nr_uzytkownika, Srodki_Transportu_nr_transport) VALUES (8, 'Wyprawa testowa 8', 'Pilsko', 'Sztuczny opis wyjazdu do testów.', 'trudna', DATE '2027-09-07', DATE '2027-09-12', 2200, NULL, 1);

-- Uczestnicy_wyjazdow (20)
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (20, 5, DATE '2026-12-05', 'opłacone', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (23, 8, DATE '2026-11-24', 'zaliczka', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (18, 5, DATE '2026-11-02', 'opłacone', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (18, 6, DATE '2026-11-14', 'zaliczka', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (18, 7, DATE '2026-11-25', 'opłacone', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (9, 3, DATE '2026-12-11', 'oczekuje', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (21, 4, DATE '2026-11-23', 'zaliczka', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (7, 8, DATE '2026-11-24', 'oczekuje', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (12, 1, DATE '2026-11-08', 'opłacone', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (8, 2, DATE '2026-12-02', 'oczekuje', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (12, 6, DATE '2026-12-01', 'oczekuje', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (20, 1, DATE '2026-11-20', 'opłacone', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (11, 2, DATE '2026-11-10', 'opłacone', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (9, 5, DATE '2026-11-22', 'zaliczka', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (16, 8, DATE '2026-11-17', 'oczekuje', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (25, 2, DATE '2026-11-11', 'zaliczka', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (7, 6, DATE '2026-11-02', 'opłacone', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (6, 1, DATE '2026-12-04', 'oczekuje', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (24, 2, DATE '2026-11-10', 'zaliczka', 'uczestnik');
INSERT INTO Uczestnicy_wyjazdow (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu, data_zgloszenia, status_platnosci, rola_w_wyjezdzie) VALUES (10, 7, DATE '2026-12-05', 'opłacone', 'uczestnik');

-- Zdobyte_szczyty (15)
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (18, 15, DATE '2026-02-28', 5);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (15, 1, DATE '2026-07-04', 5);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (11, 2, DATE '2025-11-16', 2);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (16, 15, DATE '2026-04-10', 2);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (20, 12, DATE '2026-07-18', 2);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (7, 9, DATE '2026-07-24', 4);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (17, 14, DATE '2026-06-14', 2);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (20, 7, DATE '2025-09-11', 5);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (10, 7, DATE '2026-02-08', 3);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (14, 13, DATE '2026-06-10', 1);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (12, 4, DATE '2025-06-15', 3);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (8, 13, DATE '2026-01-28', 3);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (12, 2, DATE '2025-09-08', 5);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (19, 3, DATE '2025-11-24', 4);
INSERT INTO Zdobyte_szczyty (Uzytkownik_nr_uzytkownika, Szczyt_nr_szczytu, data_wejscia, ocena_trudnosci) VALUES (9, 13, DATE '2026-07-19', 3);

-- Posty (12)
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (1, 'Testowy post nr 1: relacja z wycieczki.', DATE '2026-10-06', '/zdjecia/test_1.jpg', 12);
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (2, 'Testowy post nr 2: relacja z wycieczki.', DATE '2026-10-11', '/zdjecia/test_2.jpg', 3);
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (3, 'Testowy post nr 3: relacja z wycieczki.', DATE '2026-10-16', NULL, 8);
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (4, 'Testowy post nr 4: relacja z wycieczki.', DATE '2026-10-21', '/zdjecia/test_4.jpg', 4);
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (5, 'Testowy post nr 5: relacja z wycieczki.', DATE '2026-10-26', '/zdjecia/test_5.jpg', 8);
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (6, 'Testowy post nr 6: relacja z wycieczki.', DATE '2026-10-31', NULL, 16);
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (7, 'Testowy post nr 7: relacja z wycieczki.', DATE '2026-11-05', '/zdjecia/test_7.jpg', 7);
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (8, 'Testowy post nr 8: relacja z wycieczki.', DATE '2026-11-10', '/zdjecia/test_8.jpg', 11);
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (9, 'Testowy post nr 9: relacja z wycieczki.', DATE '2026-11-15', NULL, 7);
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (10, 'Testowy post nr 10: relacja z wycieczki.', DATE '2026-11-20', '/zdjecia/test_10.jpg', 16);
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (11, 'Testowy post nr 11: relacja z wycieczki.', DATE '2026-11-25', '/zdjecia/test_11.jpg', 20);
INSERT INTO Posty (nr_posta, tresc, data_publikacji, sciezka_zdjecia, Uzytkownik_nr_uzytkownika) VALUES (12, 'Testowy post nr 12: relacja z wycieczki.', DATE '2026-11-30', NULL, 20);

-- Komentarze (15)
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (1, 'Też tam byłem.', DATE '2026-10-11', 1, 12);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (2, 'Świetna trasa!', DATE '2026-11-30', 11, 4);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (3, 'Piękne widoki.', DATE '2026-11-08', 7, 6);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (4, 'Jakie były warunki?', DATE '2026-11-05', 7, 24);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (5, 'Też tam byłem.', DATE '2026-11-08', 7, 24);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (6, 'Piękne widoki.', DATE '2026-10-12', 2, 5);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (7, 'Piękne widoki.', DATE '2026-10-10', 1, 15);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (8, 'Piękne widoki.', DATE '2026-11-29', 11, 20);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (9, 'Jakie były warunki?', DATE '2026-11-11', 8, 18);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (10, 'Piękne widoki.', DATE '2026-11-15', 9, 1);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (11, 'Świetna trasa!', DATE '2026-12-04', 12, 24);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (12, 'Też tam byłem.', DATE '2026-10-17', 3, 7);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (13, 'Jakie były warunki?', DATE '2026-10-07', 1, 10);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (14, 'Piękne widoki.', DATE '2026-11-19', 9, 11);
INSERT INTO Komentarze (nr_komentarza, tresc, data_publikacji, Post_nr_posta, Uzytkownicy_nr_uzytkownika) VALUES (15, 'Dzięki za relację.', DATE '2026-10-29', 5, 5);

COMMIT;

-- ustawienie sekwencji za ostatnim wstawionym ID
ALTER SEQUENCE seq_komentarze RESTART START WITH 16;
ALTER SEQUENCE seq_kraje RESTART START WITH 6;
ALTER SEQUENCE seq_lokalizacje RESTART START WITH 11;
ALTER SEQUENCE seq_pasma_gorskie RESTART START WITH 7;
ALTER SEQUENCE seq_posty RESTART START WITH 13;
ALTER SEQUENCE seq_schroniska RESTART START WITH 9;
ALTER SEQUENCE seq_srodki_transportu RESTART START WITH 5;
ALTER SEQUENCE seq_szczyty RESTART START WITH 16;
ALTER SEQUENCE seq_trasy RESTART START WITH 11;
ALTER SEQUENCE seq_uzytkownicy RESTART START WITH 28;
ALTER SEQUENCE seq_wyjazdy RESTART START WITH 9;
