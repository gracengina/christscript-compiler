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
character DonkeyOwner;
character ChiefPriests;
character Judas;
character Guards;
character Pilate;
character Crowd;
character CriminalLeft;
character CriminalRight;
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
location Roof;
location Bethsaida;
location Boat;
location Bethany;
location MountOfOlives;
location UpperRoom;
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
    } else {
        speak Gabriel, "Nothing is impossible with God.";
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
    if guestRoomsAvailable > 0 {
        speak Mary, "We have found a room in the inn.";
    } else {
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
    Christ herodDead: bool = true;
    if herodDead {
        speak Joseph, "Herod is dead; it is safe to return to Nazareth.";
        move Joseph to Nazareth;
        move Mary to Nazareth;
        move Jesus to Nazareth;
    }
}

scene TempleAndWilderness at Jerusalem {
    Christ JesusAge: int = 12;
    Christ daysSearching: int = 3;
    Christ wildernessDays: int = 40;
    if JesusAge == 12 {
        move Mary to Jerusalem;
        move Joseph to Jerusalem;
        move Jesus to Temple;
        speak Jesus, "Teaching and asking questions among the teachers in the Temple.";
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
    Christ jarsFilled: int = 0;
    Christ wineAvailable: bool = false;
    speak Mary, "They have no more wine.";
    repeat jars {
        jarsFilled = jarsFilled + 1;
        speak Servants, "Filling stone jar with water.";
    }
    if jarsFilled == jars {
        wineAvailable = true;
    }
    if wineAvailable {
        speak Master, "The water has become fine wine!";
    }
}

scene TeachingsAndMiracles at Hillside {
    move Jesus to Hillside;
    speak Jesus, "Blessed are the merciful, peacemakers, and humble.";

    move Jesus to Capernaum;
    move Disciples to Roof;
    move ParalysedMan to Roof;
    speak Disciples, "We lower the paralysed man through the roof to Jesus.";
    move ParalysedMan to Capernaum;
    speak Jesus, "Get up, take your mat, and go home.";

    move Jesus to Bethsaida;
    Christ loaves: int = 5;
    Christ fish: int = 2;
    Christ menFed: int = 5000;
    Christ totalItems: int = loaves + fish;
    if totalItems > 0 and menFed >= 5000 {
        speak Jesus, "Give thanks and distribute the food.";
        loaves = 0;
        fish = 0;
        Christ basketsLeft: int = 12;
        Christ basketsCollected: int = 0;
        repeat basketsLeft {
            basketsCollected = basketsCollected + 1;
            speak Disciples, "Collecting a basket of leftovers.";
        }
    } else {
        speak Disciples, "There is not enough food here.";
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
    move Disciples to MountOfOlives;
    speak Jesus, "Go and bring a donkey for the entry.";
    move Disciples to Road;
    speak DonkeyOwner, "Take the donkey; the Lord needs it.";
    move Disciples to MountOfOlives;
    move Jesus to Jerusalem;
    speak Crowd, "Hosanna in the highest!";

    move Jesus to Temple;
    speak Jesus, "My house will be called a house of prayer, not a den of robbers!";
    move ChiefPriests to Temple;
    speak Judas, "What will you give me to hand him over?";
    speak ChiefPriests, "We will pay you thirty pieces of silver.";
    if silverPieces == 30 {
        speak Judas, "Agreed, thirty pieces of silver.";
    }

    move Jesus to UpperRoom;
    move Disciples to UpperRoom;
    move Judas to UpperRoom;
    speak Jesus, "I wash your feet so that you serve one another.";
    speak Jesus, "This is my body and my blood.";
    move Judas to Road;
}

scene GethsemaneAndDenial at Gethsemane {
    Christ prayerRounds: int = 3;
    Christ denials: int = 3;
    move Jesus to Gethsemane;
    move Peter to Gethsemane;
    move James to Gethsemane;
    move John to Gethsemane;
    repeat prayerRounds {
        speak Jesus, "Watch and pray with me.";
        speak James, "Our eyes are heavy; we have fallen asleep.";
        speak John, "Forgive us, Lord, we slept again.";
    }
    move Judas to Gethsemane;
    move Guards to Gethsemane;
    speak Guards, "We arrest Jesus of Nazareth.";
    move Jesus to Courtyard;
    move Peter to Courtyard;
    repeat denials {
        speak Peter, "I do not know him!";
    }
    speak Peter, "The rooster has crowed; I weep bitterly.";
}

scene TrialAndCrucifixion at JudgementHall {
    move Jesus to JudgementHall;
    move ChiefPriests to JudgementHall;
    speak ChiefPriests, "He claims to be King of the Jews!";
    speak Pilate, "What shall I do with Jesus?";
    speak Crowd, "Crucify him!";

    move Jesus to Golgotha;
    move Mary to Golgotha;
    move CriminalLeft to Golgotha;
    move CriminalRight to Golgotha;
    speak CriminalLeft, "Save yourself and us!";
    speak CriminalRight, "Remember me when you come into your kingdom.";
    speak Jesus, "It is finished.";

    move JosephArimathea to Tomb;
    speak JosephArimathea, "I place him in the tomb and roll the stone.";
}

scene ResurrectionAndAscension at Tomb {
    Christ thirdDay: int = 3;
    Christ postResurrectionDays: int = 40;
    move MaryMagdalene to Tomb;
    if thirdDay == 3 {
        speak MaryMagdalene, "The stone is moved! He is risen!";
        move Jesus to Tomb;
        speak Jesus, "Mary, do not be afraid; go and tell my brothers.";
        speak MaryMagdalene, "I have seen the Lord!";
    }
    move Jesus to Emmaus;
    speak Disciples, "We recognized him when he broke the bread.";
    move Thomas to Jerusalem;
    speak Thomas, "My Lord and my God!";
    if postResurrectionDays == 40 {
        move Jesus to MountOfOlives;
        move Disciples to MountOfOlives;
        speak Jesus, "Go and make disciples of all nations.";
        speak Disciples, "He is lifted up into heaven before our eyes!";
        move Disciples to Jerusalem;
    } else {
        speak Jesus, "Remain in Jerusalem and wait for the promise.";
    }
}