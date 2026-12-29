// ChristScript adaptation: from the Annunciation to the Ascension.
// Each change of setting is a separate scene. Variables are local to their scene.

// ---------- Characters ----------
character Gabriel;
character Tempter;
character Mary;
character Elizabeth;
character Joseph;
character Jesus;
character Shepherds;
character Angel;
character WiseMen;
character Herod;
character Teachers;
character JohnBaptist;
character Peter;
character Andrew;
character James;
character John;
character Disciples;
character Servants;
character Master;
character Friends;
character ParalysedMan;
character Crowd;
character Martha;
character MaryBethany;
character Lazarus;
character Mourners;
character ChiefPriests;
character Judas;
character Guards;
character Bystanders;
character Pilate;
character CriminalLeft;
character CriminalRight;
character Followers;
character JosephArimathea;
character MaryMagdalene;
character Women;
character Messenger;
character Cleopas;
character Companion;
character Thomas;

// ---------- Locations ----------
location Nazareth;
location Judea;
location Road;
location Lodging;
location Manger;
location Fields;
location Jerusalem;
location HerodPalace;
location Bethlehem;
location Egypt;
location Temple;
location JordanRiver;
location Wilderness;
location SeaOfGalilee;
location Cana;
location Hillside;
location Capernaum;
location Bethsaida;
location Boat;
location Bethany;
location Tomb;
location MountOfOlives;
location UpperRoom;
location Gethsemane;
location Courtyard;
location Council;
location Praetorium;
location Golgotha;
location EmmausRoad;
location Emmaus;

// ---------- Birth and childhood ----------
scene Annunciation at Nazareth {
    Christ promisedName: text = "Jesus";
    Christ accepted: bool = false;
    move Gabriel to Nazareth;
    speak Gabriel, "Greetings, Mary. You will bear a son.";
    speak Gabriel, "You are to give him this name:";
    speak Gabriel, promisedName;
    speak Mary, "I am the Lord's servant. Let it be as you have said.";
    accepted = true;
    if accepted {
        move Gabriel to Road;
    }
}

scene VisitToElizabeth at Judea {
    move Mary to Judea;
    speak Mary, "I have come to the hill country of Judea to see you.";
    speak Elizabeth, "Blessed are you among women! Welcome, Mary.";
    speak Mary, "My soul rejoices in God.";
    move Mary to Nazareth;
}

scene JosephsDream at Nazareth {
    Christ josephTroubled: bool = true;
    move Joseph to Nazareth;
    speak Gabriel, "Joseph, do not be afraid to take Mary as your wife.";
    josephTroubled = false;
    if not josephTroubled {
        speak Joseph, "I will remain with you, Mary.";
    }
}

scene JourneyToBethlehem at Road {
    Christ censusAnnounced: bool = true;
    if censusAnnounced {
        speak Joseph, "A census is ordered. We must go to Bethlehem.";
        move Joseph to Road;
        move Mary to Road;
        move Joseph to Bethlehem;
        move Mary to Bethlehem;
    }
}

scene CrowdedLodging at Lodging {
    Christ guestRooms: int = 0;
    move Joseph to Lodging;
    move Mary to Lodging;
    if guestRooms > 0 {
        speak Joseph, "There is a room for us.";
    } else {
        speak Joseph, "No guest room is left. We must find shelter elsewhere.";
        move Joseph to Manger;
        move Mary to Manger;
    }
}

scene BirthAtTheManger at Manger {
    Christ infantBorn: bool = false;
    speak Mary, "The time has come.";
    move Jesus to Manger;
    infantBorn = true;
    if infantBorn {
        speak Mary, "I lay my son Jesus in the manger.";
    }
}

scene ShepherdsByNight at Fields {
    Christ flockWatched: bool = true;
    move Shepherds to Fields;
    if flockWatched {
        speak Shepherds, "The night is quiet and our sheep are safe.";
        move Angel to Fields;
        speak Angel, "Today in Bethlehem a Saviour has been born to you.";
        speak Shepherds, "Let us go and see.";
    }
}

scene ShepherdsAtTheManger at Manger {
    Christ familyFound: bool = false;
    move Shepherds to Manger;
    familyFound = true;
    if familyFound {
        speak Shepherds, "We have found Mary, Joseph and the child.";
    }
    move Shepherds to Fields;
    speak Shepherds, "Glory and praise to God!";
}

scene WiseMenBeforeHerod at HerodPalace {
    move WiseMen to Jerusalem;
    speak WiseMen, "Where is the child born to be king of the Jews?";
    move WiseMen to HerodPalace;
    speak Herod, "Go to Bethlehem, search carefully and report to me.";
}

scene WiseMenVisit at Bethlehem {
    Christ giftsToPresent: int = 3;
    Christ giftsPresented: int = 0;
    Christ starVisible: bool = true;
    if starVisible {
        speak WiseMen, "The star goes ahead of us.";
        move WiseMen to Bethlehem;
    }
    repeat giftsToPresent {
        giftsPresented = giftsPresented + 1;
        if giftsPresented == 1 {
            speak WiseMen, "We offer gold.";
        }
        if giftsPresented == 2 {
            speak WiseMen, "We offer frankincense.";
        }
        if giftsPresented == 3 {
            speak WiseMen, "We offer myrrh.";
        }
    }
    if giftsPresented == giftsToPresent {
        speak WiseMen, "We are warned in a dream not to return to Herod.";
        move WiseMen to Road;
    }
}

scene EscapeToEgypt at Egypt {
    Christ josephWarned: bool = true;
    if josephWarned {
        speak Joseph, "I was warned in a dream. Herod seeks the child.";
        move Joseph to Egypt;
        move Mary to Egypt;
        move Jesus to Egypt;
    }
}

scene ReturnToNazareth at Nazareth {
    Christ herodAlive: bool = true;
    herodAlive = false;
    if not herodAlive {
        speak Joseph, "Herod has died. We can go home.";
        move Joseph to Nazareth;
        move Mary to Nazareth;
        move Jesus to Nazareth;
    }
}

scene PassoverAtTwelve at Jerusalem {
    Christ age: int = 12;
    if age >= 12 {
        move Mary to Jerusalem;
        move Joseph to Jerusalem;
        move Jesus to Jerusalem;
        speak Joseph, "We have kept the Passover. It is time to go home.";
    }
}

scene SearchForJesus at Road {
    Christ jesusWithCompany: bool = false;
    Christ daysSearched: int = 0;
    move Mary to Road;
    move Joseph to Road;
    if not jesusWithCompany {
        speak Mary, "Jesus is not among our companions!";
        move Mary to Jerusalem;
        move Joseph to Jerusalem;
        repeat 3 {
            daysSearched = daysSearched + 1;
            speak Joseph, "Another day of searching.";
        }
        if daysSearched == 3 {
            speak Mary, "It is the third day. Let us look in the temple.";
        }
    }
}

scene FoundInTheTemple at Temple {
    move Jesus to Temple;
    speak Teachers, "His questions and answers amaze us.";
    speak Jesus, "How should I understand this teaching?";
    move Mary to Temple;
    move Joseph to Temple;
    speak Mary, "Son, we have been anxiously searching for you.";
    speak Jesus, "Did you not know I must be in my Father's house?";
    move Jesus to Nazareth;
    move Mary to Nazareth;
    move Joseph to Nazareth;
}

// ---------- Ministry ----------
scene Baptism at JordanRiver {
    Christ baptised: bool = false;
    move JohnBaptist to JordanRiver;
    speak JohnBaptist, "Prepare the way of the Lord!";
    move Jesus to JordanRiver;
    speak JohnBaptist, "I baptise you with water.";
    baptised = true;
    if baptised {
        move Jesus to Wilderness;
    }
}

scene Temptation at Wilderness {
    Christ totalDays: int = 40;
    Christ dayCount: int = 0;
    Christ temptations: int = 0;
    Christ resisted: int = 0;
    repeat totalDays {
        dayCount = dayCount + 1;
    }
    move Tempter to Wilderness;
    repeat 3 {
        temptations = temptations + 1;
        if temptations == 1 {
            speak Tempter, "You are hungry. Turn these stones into bread.";
            speak Jesus, "People do not live on bread alone.";
        }
        if temptations == 2 {
            speak Tempter, "Throw yourself from the temple. Angels will catch you.";
            speak Jesus, "Do not put the Lord your God to the test.";
        }
        if temptations == 3 {
            speak Tempter, "Bow to me, and all these kingdoms are yours.";
            speak Jesus, "I will worship and serve God alone.";
        }
        resisted = resisted + 1;
    }
    if dayCount == totalDays and resisted == 3 {
        move Tempter to Road;
        move Jesus to SeaOfGalilee;
    }
}

scene CallingTheFishermen at SeaOfGalilee {
    Christ followers: int = 0;
    Christ apostles: int = 12;
    move Jesus to SeaOfGalilee;
    move Peter to SeaOfGalilee;
    move Andrew to SeaOfGalilee;
    speak Jesus, "Peter and Andrew, follow me.";
    speak Peter, "We leave our nets.";
    followers = followers + 2;
    move James to SeaOfGalilee;
    move John to SeaOfGalilee;
    speak Jesus, "James and John, follow me.";
    speak James, "We leave our boat.";
    followers = followers + 2;
    speak Jesus, "I will choose twelve to be my apostles.";
    repeat apostles - followers {
        followers = followers + 1;
        speak Jesus, "Come, you too are chosen.";
    }
}

scene WeddingAtCana at Cana {
    Christ jars: int = 6;
    Christ jarsFilled: int = 0;
    Christ wineAvailable: bool = false;
    Christ drink: text = "There is no more wine.";
    move Mary to Cana;
    move Jesus to Cana;
    move Servants to Cana;
    move Master to Cana;
    speak Mary, drink;
    speak Jesus, "Fill the six stone jars with water.";
    repeat jars {
        jarsFilled = jarsFilled + 1;
        if jarsFilled == 1 { speak Servants, "The first jar is full."; }
        if jarsFilled == 2 { speak Servants, "The second jar is full."; }
        if jarsFilled == 3 { speak Servants, "The third jar is full."; }
        if jarsFilled == 4 { speak Servants, "The fourth jar is full."; }
        if jarsFilled == 5 { speak Servants, "The fifth jar is full."; }
        if jarsFilled == 6 { speak Servants, "The sixth jar is full."; }
    }
    if jarsFilled == jars {
        speak Jesus, "Now take some to the master of the feast.";
        speak Servants, "Master, please taste this.";
        wineAvailable = true;
        drink = "This water has become wine, and the best of the feast!";
    }
    if wineAvailable {
        speak Master, drink;
    }
}

scene SermonOnTheHillside at Hillside {
    move Jesus to Hillside;
    move Crowd to Hillside;
    speak Jesus, "Blessed are the merciful and the peacemakers.";
    speak Jesus, "Be humble, and love one another.";
    speak Jesus, "Let us go from village to village to teach and heal.";
    move Jesus to Nazareth;
    speak Jesus, "Good news for this village.";
    move Jesus to Bethany;
    speak Jesus, "Bring me your sick, and they will be healed.";
}

scene HealingAtCapernaum at Capernaum {
    Christ doorBlocked: bool = true;
    Christ paralysed: bool = true;
    move Jesus to Capernaum;
    move Crowd to Capernaum;
    move Friends to Capernaum;
    move ParalysedMan to Capernaum;
    if doorBlocked and paralysed {
        speak Friends, "We cannot get through. Lower him through the roof.";
    }
    speak Jesus, "Friend, your sins are forgiven. Rise and take your mat.";
    paralysed = false;
    if not paralysed {
        speak ParalysedMan, "I can walk! I will carry my mat home.";
        move ParalysedMan to Road;
    }
}

scene FeedingTheCrowd at Bethsaida {
    Christ loaves: int = 5;
    Christ fish: int = 2;
    Christ menToFeed: int = 5000;
    Christ menFed: int = 0;
    Christ basketsCollected: int = 0;
    move Jesus to Bethsaida;
    move Disciples to Bethsaida;
    move Crowd to Bethsaida;
    speak Disciples, "The people are hungry and we have very little.";
    if loaves == 5 and fish == 2 {
        speak Disciples, "Only five loaves and two fish.";
        speak Jesus, "Have the people sit down.";
        speak Jesus, "Father, we give you thanks.";
        speak Disciples, "We pass the food to everyone.";
        loaves = loaves - 5;
        fish = fish - 2;
        menFed = menToFeed;
    }
    if menFed == menToFeed {
        repeat 12 {
            basketsCollected = basketsCollected + 1;
            speak Disciples, "Another basket of leftovers.";
        }
    }
    if basketsCollected == 12 {
        speak Disciples, "Twelve baskets are left over!";
    }
}

scene StormOnTheSea at Boat {
    Christ storm: bool = false;
    Christ afraid: bool = false;
    Christ jesusAsleep: bool = true;
    move Jesus to Boat;
    move Disciples to Boat;
    storm = true;
    afraid = storm;
    if afraid and jesusAsleep {
        speak Disciples, "Teacher, wake up! We are going to drown!";
        jesusAsleep = false;
    }
    if not jesusAsleep {
        speak Jesus, "Peace! Be still!";
        storm = false;
        afraid = false;
    }
    if not storm {
        speak Disciples, "Even the wind and the waves obey him!";
    }
}

scene MourningAtBethany at Bethany {
    Christ daysInTomb: int = 4;
    move Martha to Bethany;
    move MaryBethany to Bethany;
    move Mourners to Bethany;
    speak MaryBethany, "Our brother Lazarus is gone.";
    move Jesus to Bethany;
    speak Martha, "Lord, if you had been here, he would not have died.";
    speak Jesus, "I am the resurrection and the life.";
    if daysInTomb == 4 {
        speak Martha, "He has been in the tomb four days.";
    }
}

scene RaisingOfLazarus at Tomb {
    Christ lazarusAlive: bool = false;
    move Jesus to Tomb;
    move Martha to Tomb;
    move Mourners to Tomb;
    speak Jesus, "Lazarus, come out!";
    move Lazarus to Tomb;
    lazarusAlive = true;
    if lazarusAlive {
        speak Mourners, "He is alive! We can hardly believe it.";
        move Lazarus to Bethany;
    }
}

// ---------- Passion ----------
scene SendingForTheDonkey at MountOfOlives {
    Christ messengers: int = 2;
    Christ sent: int = 0;
    Christ donkeyObtained: bool = false;
    move Jesus to MountOfOlives;
    move Disciples to MountOfOlives;
    speak Jesus, "Two of you, go ahead and bring me a donkey.";
    repeat messengers {
        sent = sent + 1;
    }
    if sent == 2 {
        move Disciples to Road;
        speak Disciples, "The Lord needs this donkey.";
        donkeyObtained = true;
        move Disciples to MountOfOlives;
    }
    if donkeyObtained {
        move Jesus to Jerusalem;
    }
}

scene TriumphalEntry at Jerusalem {
    Christ branches: int = 12;
    Christ waved: int = 0;
    move Crowd to Jerusalem;
    speak Jesus, "I enter Jerusalem riding on a donkey.";
    repeat branches {
        waved = waved + 1;
        speak Crowd, "We lay a palm branch on the road.";
    }
    if waved == branches {
        repeat 3 {
            speak Crowd, "Hosanna! Blessed is he who comes in the name of the Lord!";
        }
    }
}

scene CleansingTheTemple at Temple {
    Christ tradersPresent: bool = true;
    move Jesus to Temple;
    if tradersPresent {
        speak Jesus, "My house is a house of prayer, not a den of robbers!";
        tradersPresent = false;
    }
    if not tradersPresent {
        speak Jesus, "Now listen, and I will teach you.";
    }
}

scene Betrayal at Council {
    Christ silver: int = 0;
    Christ price: int = 30;
    move ChiefPriests to Council;
    move Judas to Council;
    speak Judas, "What will you give me if I hand him over?";
    speak ChiefPriests, "Thirty pieces of silver.";
    silver = silver + price;
    if silver == 30 {
        speak Judas, "Agreed.";
    }
}

scene LastSupper at UpperRoom {
    Christ disciplesAtTable: int = 12;
    Christ feetWashed: int = 0;
    move Jesus to UpperRoom;
    move Disciples to UpperRoom;
    move Judas to UpperRoom;
    speak Jesus, "This bread is my body. I give thanks and break it.";
    speak Jesus, "This cup is the covenant in my blood.";
    speak Jesus, "Soon I will be taken from you.";
    repeat disciplesAtTable {
        feetWashed = feetWashed + 1;
    }
    if feetWashed == disciplesAtTable {
        speak Jesus, "I have washed your feet. Serve one another.";
    }
    move Judas to Road;
    disciplesAtTable = disciplesAtTable - 1;
    if disciplesAtTable == 11 {
        speak Disciples, "We will stay with you.";
    }
}

scene PrayerInGethsemane at Gethsemane {
    Christ prayers: int = 0;
    Christ asleep: bool = false;
    move Jesus to Gethsemane;
    move Peter to Gethsemane;
    move James to Gethsemane;
    move John to Gethsemane;
    repeat 3 {
        prayers = prayers + 1;
        speak Jesus, "Stay here and keep watch while I pray.";
        asleep = true;
        if asleep {
            speak Peter, "Our eyes are heavy... (the three fall asleep)";
            speak Jesus, "Could you not watch with me for one hour?";
            asleep = false;
        }
    }
    if prayers == 3 {
        speak Jesus, "Rise. My betrayer is here.";
        move Judas to Gethsemane;
        move Guards to Gethsemane;
        speak Judas, "Greetings, Teacher.";
        speak Guards, "Jesus of Nazareth, you are under arrest.";
    }
}

scene PetersDenial at Courtyard {
    Christ denials: int = 0;
    Christ warning: text = "Before the rooster crows, you will deny me three times.";
    move Jesus to Courtyard;
    move Peter to Courtyard;
    move Bystanders to Courtyard;
    repeat 3 {
        speak Bystanders, "Were you not with Jesus?";
        speak Peter, "I do not know him!";
        denials = denials + 1;
    }
    if denials == 3 {
        speak Bystanders, "Listen, the rooster is crowing.";
        speak Peter, "I remember what he told me:";
        speak Peter, warning;
        speak Peter, "What have I done?";
        move Peter to Road;
    }
}

scene BeforeTheCouncil at Council {
    move Jesus to Council;
    move ChiefPriests to Council;
    speak ChiefPriests, "Are you the Christ, the Son of God?";
    speak Jesus, "You have said it.";
    speak ChiefPriests, "Take him to Pilate.";
}

scene TrialBeforePilate at Praetorium {
    Christ condemned: bool = false;
    move Jesus to Praetorium;
    move Pilate to Praetorium;
    move Crowd to Praetorium;
    speak Pilate, "Are you the king of the Jews?";
    speak Jesus, "My kingdom is not of this world.";
    speak Pilate, "What shall I do with him?";
    speak Crowd, "Crucify him!";
    condemned = true;
    if condemned {
        speak Pilate, "Take him away to be crucified.";
    }
}

scene Crucifixion at Golgotha {
    Christ alive: bool = true;
    Christ others: int = 2;
    move Jesus to Golgotha;
    move CriminalLeft to Golgotha;
    move CriminalRight to Golgotha;
    move Mary to Golgotha;
    move Followers to Golgotha;
    if others == 2 {
        speak CriminalLeft, "Save yourself and us!";
        speak CriminalRight, "Jesus, remember me in your kingdom.";
    }
    speak Jesus, "It is finished.";
    alive = false;
    if not alive {
        speak Followers, "He has died.";
        move JosephArimathea to Golgotha;
        speak JosephArimathea, "Pilate has allowed me to take his body.";
    }
}

scene Burial at Tomb {
    Christ entranceSealed: bool = false;
    move JosephArimathea to Tomb;
    speak JosephArimathea, "I lay his body in this tomb.";
    speak JosephArimathea, "Now roll the large stone across the entrance.";
    entranceSealed = true;
    if entranceSealed {
        move JosephArimathea to Road;
    }
}

// ---------- Resurrection and Ascension ----------
scene EmptyTomb at Tomb {
    Christ dayInNarrative: int = 3;
    Christ stoneRolledAway: bool = false;
    Christ bodyPresent: bool = true;
    move MaryMagdalene to Tomb;
    move Women to Tomb;
    if dayInNarrative == 3 {
        stoneRolledAway = true;
        bodyPresent = false;
    }
    if stoneRolledAway and not bodyPresent {
        speak Women, "The stone is moved and his body is not here!";
        move Messenger to Tomb;
        speak Messenger, "He is not here; he has risen. Tell his disciples.";
        speak Women, "We will take them the news.";
        move Women to Jerusalem;
    }
}

scene AppearanceToMary at Tomb {
    move Jesus to Tomb;
    speak Jesus, "Mary.";
    speak MaryMagdalene, "Teacher!";
    speak Jesus, "Go and tell my brothers.";
    move MaryMagdalene to Jerusalem;
    speak MaryMagdalene, "I have seen the Lord!";
}

scene RoadToEmmaus at EmmausRoad {
    Christ recognised: bool = false;
    move Cleopas to EmmausRoad;
    move Companion to EmmausRoad;
    move Jesus to EmmausRoad;
    speak Cleopas, "Have you not heard what happened in Jerusalem?";
    speak Jesus, "Let me explain what the prophets said.";
    if not recognised {
        speak Companion, "It is getting late. Stay and eat with us.";
    }
}

scene SupperAtEmmaus at Emmaus {
    Christ recognised: bool = false;
    move Cleopas to Emmaus;
    move Companion to Emmaus;
    move Jesus to Emmaus;
    speak Jesus, "I give thanks and break the bread.";
    recognised = true;
    if recognised {
        speak Cleopas, "It is the Lord!";
        move Cleopas to Jerusalem;
        move Companion to Jerusalem;
    }
}

scene AppearanceToDisciples at Jerusalem {
    Christ thomasPresent: bool = false;
    move Disciples to Jerusalem;
    move Jesus to Jerusalem;
    speak Jesus, "Peace be with you.";
    if not thomasPresent {
        move Thomas to Jerusalem;
        speak Disciples, "Thomas, we have seen the Lord!";
        speak Thomas, "I will not believe until I see and touch his wounds.";
    }
}

scene ThomasBelieves at Jerusalem {
    Christ thomasDoubts: bool = true;
    move Jesus to Jerusalem;
    speak Jesus, "Thomas, touch my hands. Stop doubting and believe.";
    thomasDoubts = false;
    if not thomasDoubts {
        speak Thomas, "My Lord and my God!";
    }
}

scene Ascension at MountOfOlives {
    Christ appearanceDays: int = 40;
    Christ day: int = 0;
    Christ ascended: bool = false;
    repeat appearanceDays {
        day = day + 1;
        if day == 1 {
            speak Disciples, "He is risen and is with us.";
        }
        if day == 8 {
            speak Jesus, "Peace be with you again.";
        }
        if day == 20 {
            speak Jesus, "Peter, feed my sheep.";
        }
        if day == 40 {
            speak Jesus, "Come with me to the Mount of Olives.";
        }
    }
    move Jesus to MountOfOlives;
    move Disciples to MountOfOlives;
    if day == appearanceDays {
        speak Jesus, "Go and make disciples of all nations.";
        ascended = true;
    }
    if ascended {
        speak Disciples, "He is taken up into heaven!";
        move Disciples to Jerusalem;
    }
}
