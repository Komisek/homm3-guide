# Průvodce HoMM3 deskovkou (neoficiální)

[English version](README.md)

Aplikace pro Android pro hráče deskové hry *Heroes of Might & Magic III: The Board Game*. Funguje bez internetu. Na otázky
k pravidlům odpovídá i se stránkou, kde odpověď stojí, krok za krokem připraví scénář, provede vás koly i souboji a ví, ve
které krabici a na kterém tácu co leží. Česky a anglicky.

> Unofficial fan-made guide. Heroes of Might & Magic III: The Board Game © Archon Studio; Heroes of Might and Magic is a trademark of Ubisoft. Not affiliated.

Tohle je neoficiální průvodce od fanouška. Práva ke hře Heroes of Might & Magic III: The Board Game má Archon Studio, Heroes
of Might and Magic je ochranná známka společnosti Ubisoft. Projekt s nimi není nijak spojen.

**K použití potřebujete samotnou deskovou hru.** Průvodce vysvětluje pravidla vlastními slovy. Neobsahuje žádné oficiální
obrázky, karty, fotky ani stránky z knih.

<p align="center">
  <img src="docs/screenshots/cs-setup.png" width="19%" alt="Příprava scénáře: kterou figurku hrdiny vzít a ve které krabici a na kterém tácu leží">
  <img src="docs/screenshots/cs-round.png" width="19%" alt="Průvodce kolem: co udělat na začátku 3. kola a kdo má jaký příjem">
  <img src="docs/screenshots/cs-combat.png" width="19%" alt="Průvodce soubojem: která jednotka je na řadě a co smí">
  <img src="docs/screenshots/cs-rules.png" width="19%" alt="Článek o ochromení s odkazy na stránky pravidel">
  <img src="docs/screenshots/cs-boxes.png" width="19%" alt="Mapa tácu s kódy přihrádek">
</p>

## Co umí

* **Pravidla.** 115 krátkých článků o přípravě, tazích, soubojích, hře jednoho hráče i týmů, o rozšířeních, Battlefieldu a
  turnajích. U každého pravidla je oficiální zdroj a stránka; klepnutím se v prohlížeči otevře PDF vydavatele na tom místě.
  K tomu 198 oficiálních odpovědí, slovníček v obou jazycích, symboly, 198 karet jednotek, 64 hrdinů, města, místa na mapě
  a dílky mapy.
* **Sporná místa.** Kde se oficiální texty liší nebo mlčí, průvodce to řekne: 37 míst i s tím, co který text říká. Mnohá
  rozhodl pozdější oficiální text. U 12 z nich si způsob hry vybere váš stůl; průvodce navrhne řešení, kde to jde, a volbu
  označí jako pravidlo stolu, ne jako oficiální.
* **Hledání** ve všem najednou, v obou jazycích, s diakritikou i bez ní.
* **Scénáře.** Všech 61 scénářů z deseti Knih misí, Úvodní scénář, tři turnajové scénáře a módy Battlefieldu. Vybírat lze
  podle počtu hráčů, délky, módu a krabic, které máte. Kampaně si pamatují výsledky. Spoilery zůstanou zavřené, dokud je
  sami neotevřete.
* **Příprava.** Zvolte scénář, frakce a hrdiny a odškrtávejte seznam: výchozí hodnoty, balíčky, dílky a kde je najít,
  například „Krabice 1 › Tác s figurkami TM1 › přihrádka C8“.
* **U stolu.** Průvodce koly a tahy s událostmi scénáře. Počítadla úrovně, surovin, příjmu a morálky, armáda a poznámky.
  Průvodce soubojem s pořadím jednotek, poškozením, odvetným útokem, obléháním a ústupem. Strážci políčka, směna, vítězné
  body a uklízení hry. Rozehraná hra se ukládá po každé změně a změny jdou vracet.
* **Krabice.** Co kde leží, pět oficiálních táců s figurkami a jejich kódy a všech 1397 řádků oficiálních průvodců obsahem.
  Přiložený profil uložení je příklad jednoho majitele. Můžete si zapsat vlastní místa, načíst profil od někoho jiného, nebo
  profil nepoužívat.

## Co neví

Průvodce říká jen to, co stojí v oficiálních dokumentech, a co nechávají otevřené, to pojmenuje. Knihy třeba ukazují u
jednotek frakcí jen stranu hrstky. Hodnoty tlupy můžete jednou opsat ze svých karet a průvodce je pak použije v každém
souboji. Účinky jednotlivých karet a budov popsané nejsou. Úplný seznam je v [docs/ROADMAP.md](docs/ROADMAP.md) (anglicky).

## Stav

Verze 0.8.0. Zdrojový kód je hotový natolik, že se s aplikací dá hrát, ale **ke stažení zatím nic není**. Automatické testy
otevírají všechny stránky aplikace v obou jazycích a hrají ukázkové partie na napodobeném Androidu 15, hlavní cesty i na
Androidu 8. Na skutečném telefonu ani při skutečné hře ji zatím nikdo nevyzkoušel a české texty ještě čekají na druhého čtenáře.

## Sestavení

Potřebujete JDK 17 nebo novější a Android SDK s platformou 36.

```
git clone https://github.com/Komisek/homm3-guide.git
cd homm3-guide
./scripts/build-apk.sh
```

Skript spustí testy a vytvoří `dist/homm3-guide-debug.apk` pro Android 8.0 a novější. Víc je v
[docs/building.md](docs/building.md) (anglicky).

## Soukromí

Aplikace nechce vůbec žádné oprávnění, ani k internetu. Nemá reklamy, účty ani sledování. Odkazy se otevírají ve vašem
prohlížeči. Hry a nastavení zůstávají v zařízení; můžete je uložit do souboru a zase načíst. Pokud máte v Androidu zapnuté
zálohování zařízení, týká se i těchto dat.

## Našli jste chybu?

[Napište ji prosím do issues](https://github.com/Komisek/homm3-guide/issues), česky nebo anglicky, a uveďte oficiální dokument
a stránku. Fotky ani skeny karet a stránek nepřikládejte.

## Licence

* **Zdrojový kód** je pod [licencí MIT](LICENSE).
* **Obsah hry** pod ní není. Pravidla, scénáře, názvy, herní pojmy, hodnoty a seznamy komponent hry Heroes of Might & Magic III:
  The Board Game patří Archon Studiu a jeho poskytovatelům licencí. Průvodce je popisuje vlastními slovy. Podrobnosti a
  kontakt pro držitele práv jsou v souboru [NOTICE](NOTICE).
* Knihovny v aplikaci jsou pod licencí Apache 2.0. Jejich seznam je v aplikaci: Více › O aplikaci.

Dokumentace pro vývojáře je anglicky, rozcestník najdete v [README.md](README.md#for-developers).
