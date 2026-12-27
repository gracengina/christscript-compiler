// Full ChristScript Adaptation: The Story of Christ (Annunciation to Ascension)
character Gabriel;
character Mary;
character Elizabeth;
character Joseph;
character Shepherds;
character WiseMen;
character Herod;
character Jesus;
character JohnBaptist;
character Peter;
character Andrew;
character James;
character John;
character Servants;
character Master;
character ParalysedMan;
character Disciples;
character Lazarus;
character Martha;
character Judas;
character Pilate;
character Crowd;
character JosephArimathea;
character MaryMagdalene;
character Thomas;

location Nazareth;
location Judea;
location Road;
location Bethlehem;
location Inn;
location Manger;
location Fields;
location Jerusalem;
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
location MountOfOlives;
location Gethsemane;
location Courtyard;
location JudgementHall;
location Golgotha;
location Tomb;
location Emmaus;

scene Annunciation at Nazareth {
    Christ accepted: bool = true;
    speak Gabriel, "You will bear a son and name him Jesus.";
    if accepted {
        speak Mary, "I am the Lord's servant. Let it be to me as you have said.";
    }
    move Mary to Judea;
    speak Elizabeth, "Blessed are you among women!";
    speak Joseph, "The dream reassures me; I will remain with Mary.";
}

scene BirthOfJesus at Nazareth {
    Christ censusDeclared: bool = true;
    Christ guestRoomsAvailable: int = 0;
    if censusDeclared {
        move Joseph to Road;
        move Mary to Road;
        move Joseph to Bethlehem;
        move Mary to Bethlehem;
    }
    move Mary to Inn;
    if guestRoomsAvailable == 0 {
        move Mary to Manger;
        move Joseph to Manger;
        speak Mary, "He is born; I lay him in the manger.";
    }
}

scene ShepherdsAndWiseMen at Fields {
    Christ giftsCount: int = 3;
    speak Gabriel, "A Saviour has been born to you in Bethlehem.";
    move Shepherds to Manger;
    speak Shepherds, "Glory to God in the highest!";
    move Shepherds to Fields;

    move WiseMen to Jerusalem;
    speak WiseMen, "Where is the one born king?";
    speak Herod, "Go and search carefully in Bethlehem.";
    move WiseMen to Manger;
    repeat giftsCount {
        speak WiseMen, "We present gold, frankincense, and myrrh.";
    }
    move WiseMen to Road;

    Christ warnedInDream: bool = true;
    if warnedInDream {
        move Joseph to Egypt;
        move Mary to Egypt;
        move Jesus to Egypt;
    }
    move Joseph to Nazareth;
    move Mary to Nazareth;
    move Jesus to Nazareth;
}

scene TempleAndWilderness at Jerusalem {
    Christ JesusAge: int = 12;
    Christ daysSearching: int = 3;
    Christ wildernessDays: int = 40;
    if JesusAge == 12 {
        move Mary to Jerusalem;
        move Joseph to Jerusalem;
        move Jesus to Temple;
        repeat daysSearching {
            speak Mary, "We have been searching for you.";
        }
        speak Jesus, "Did you not know I had to be in my Father's house?";
        move Jesus to Nazareth;
    }
    move JohnBaptist to JordanRiver;
    move Jesus to JordanRiver;
    speak JohnBaptist, "I baptize you here at the Jordan.";
    move Jesus to Wilderness;
    repeat wildernessDays {
        speak Jesus, "I resist temptation.";
    }
}

scene CallingAndCana at SeaOfGalilee {
    Christ apostlesChosen: int = 12;
    move Jesus to SeaOfGalilee;
    speak Jesus, "Follow me, Simon Peter, Andrew, James, and John.";
    move Peter to SeaOfGalilee;
    move Andrew to SeaOfGalilee;
    move James to SeaOfGalilee;
    move John to SeaOfGalilee;
    if apostlesChosen == 12 {
        speak Jesus, "Twelve apostles are chosen.";
    }

    move Jesus to Cana;
    move Mary to Cana;
    Christ jars: int = 6;
    Christ wineAvailable: bool = false;
    speak Mary, "They have no more wine.";
    repeat jars {
        speak Servants, "Filling stone jar with water.";
    }
    wineAvailable = true;
    if wineAvailable {
        speak Master, "The water has become fine wine!";
    }
}

scene TeachingsAndMiracles at Hillside {
    move Jesus to Hillside;
    speak Jesus, "Blessed are the merciful, peacemakers, and humble.";

    move Jesus to Capernaum;
    move ParalysedMan to Capernaum;
    speak Jesus, "Get up, take your mat, and go home.";

    move Jesus to Bethsaida;
    Christ loaves: int = 0;
    Christ fish: int = 0;
    Christ menFed: int = 5000;
    Christ basketsLeft: int = 12;
    Christ totalItems: int = loaves + fish;
    if totalItems > 0 and menFed >= 5000 {
        speak Jesus, "Give thanks and distribute the food.";
        loaves = 0;
        fish = 0;
        repeat basketsLeft {
            speak Disciples, "Collecting a basket of leftovers.";
        
        }
    }
}
scene StormAndLazarus at Boat {
    Christ stormActive: bool = true;
    move Disciples to Boat;
    move Jesus to Boat;
    if stormActive {
        speak Disciples, "Lord, save us! We are going to drown!";
        speak Jesus, "Quiet! Be still!";
        stormActive = false;
    }

    move Jesus to Bethany;
    Christ daysInTomb: int = 4;
    speak Martha, "Lord, my brother has been in the tomb four days.";
    if daysInTomb == 4 {
        speak Jesus, "Lazarus, come out!";
        move Lazarus to Bethany;
    }
}

scene EntryAndLastSupper at MountOfOlives {
    Christ silverPieces: int = 30;
    move Jesus to MountOfOlives;
    speak Jesus, "Go and bring a donkey for the entry.";
    move Jesus to Jerusalem;
    speak Crowd, "Hosanna in the highest!";
    move Jesus to Temple;
    speak Judas, "What will you give me to hand him over?";
    if silverPieces == 30 {
        speak Judas, "Agreed, thirty pieces of silver.";
    }
    speak Jesus, "This is my body and my blood; serve one another.";
    move Judas to Road;
}

scene GethsemaneAndDenial at Gethsemane {
    Christ prayerRounds: int = 3;
    Christ denials: int = 3;
    move Jesus to Gethsemane;
    repeat prayerRounds {
        speak Jesus, "Watch and pray with me.";
    }
    move Judas to Gethsemane;
    move Peter to Courtyard;
    repeat denials {
        speak Peter, "I do not know him!";
    }
    speak Peter, "The rooster has crowed; I weep bitterly.";
}

scene TrialAndCrucifixion at JudgementHall {
    Christ othersCrucified: int = 2;
    move Jesus to JudgementHall;
    speak Pilate, "What shall I do with Jesus?";
    speak Crowd, "Crucify him!";
    move Jesus to Golgotha;
    move Mary to Golgotha;
    if othersCrucified == 2 {
        speak Jesus, "It is finished.";
    }
    move JosephArimathea to Tomb;
    speak JosephArimathea, "I place him in the tomb and roll the stone.";
}

scene ResurrectionAndAscension at Tomb {
    Christ thirdDay: int = 3;
    Christ postResurrectionDays: int = 40;
    move MaryMagdalene to Tomb;
    if thirdDay == 3 {
        speak MaryMagdalene, "The stone is moved! He is risen!";
    }
    move Jesus to Emmaus;
    speak Disciples, "We recognized him when he broke the bread.";
    move Thomas to Jerusalem;
    speak Thomas, "My Lord and my God!";
    if postResurrectionDays == 40 {
        move Jesus to MountOfOlives;
        speak Jesus, "Go and make disciples of all nations.";
        move Disciples to Jerusalem;
    }
}