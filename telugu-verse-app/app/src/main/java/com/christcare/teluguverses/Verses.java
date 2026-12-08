package com.christcare.teluguverses;

import java.util.Random;

/**
 * Bible verses in Telugu (Telugu Old Version / పరిశుద్ధ గ్రంథము wording) and
 * English (King James Version). Each entry is
 * { Telugu reference, Telugu text, English reference, KJV text }.
 * Add or edit verses here; nothing else in the app needs to change.
 */
public final class Verses {

    private Verses() {}

    public static final String[][] ALL = {
        {"యోహాను 3:16", "దేవుడు లోకమును ఎంతో ప్రేమించెను. కాగా ఆయన తన అద్వితీయకుమారునియందు విశ్వాసముంచు ప్రతివాడును నశింపక నిత్యజీవము పొందునట్లు ఆయనను అనుగ్రహించెను.",
         "John 3:16", "For God so loved the world, that he gave his only begotten Son, that whosoever believeth in him should not perish, but have everlasting life."},
        {"కీర్తనలు 23:1", "యెహోవా నా కాపరి నాకు లేమి కలుగదు.",
         "Psalm 23:1", "The LORD is my shepherd; I shall not want."},
        {"ఫిలిప్పీయులకు 4:13", "నన్ను బలపరచువానియందే నేను సమస్తమును చేయగలను.",
         "Philippians 4:13", "I can do all things through Christ which strengtheneth me."},
        {"యిర్మీయా 29:11", "నేను మిమ్మునుగూర్చి ఉద్దేశించిన సంగతులను నేనెరుగుదును; అవి సమాధానకరమైన ఉద్దేశములేగాని హానికరమైనవి కావు; రాబోవు కాలమందు మీకు నిరీక్షణ కలుగునట్లుగా ఉద్దేశించియున్నాను; ఇదే యెహోవా వాక్కు.",
         "Jeremiah 29:11", "For I know the thoughts that I think toward you, saith the LORD, thoughts of peace, and not of evil, to give you an expected end."},
        {"సామెతలు 3:5-6", "నీ స్వబుద్ధిని ఆధారము చేసికొనక నీ పూర్ణహృదయముతో యెహోవాయందు నమ్మకముంచుము. నీ ప్రవర్తన అంతటియందు ఆయన అధికారమునకు ఒప్పుకొనుము అప్పుడు ఆయన నీ త్రోవలను సరాళము చేయును.",
         "Proverbs 3:5-6", "Trust in the LORD with all thine heart; and lean not unto thine own understanding. In all thy ways acknowledge him, and he shall direct thy paths."},
        {"యెషయా 41:10", "నీకు తోడైయున్నాను భయపడకుము నేను నీ దేవుడనై యున్నాను దిగులుపడకుము నేను నిన్ను బలపరతును నీకు సహాయము చేయువాడను నేనే నీతియను నా దక్షిణహస్తముతో నిన్ను ఆదుకొందును.",
         "Isaiah 41:10", "Fear thou not; for I am with thee: be not dismayed; for I am thy God: I will strengthen thee; yea, I will help thee; yea, I will uphold thee with the right hand of my righteousness."},
        {"మత్తయి 11:28", "ప్రయాసపడి భారము మోసికొనుచున్న సమస్త జనులారా, నా యొద్దకు రండి; నేను మీకు విశ్రాంతి కలుగజేతును.",
         "Matthew 11:28", "Come unto me, all ye that labour and are heavy laden, and I will give you rest."},
        {"యోహాను 14:6", "యేసు నేనే మార్గమును, సత్యమును, జీవమును; నా ద్వారానే తప్ప యెవడును తండ్రియొద్దకు రాడు.",
         "John 14:6", "Jesus saith unto him, I am the way, the truth, and the life: no man cometh unto the Father, but by me."},
        {"రోమీయులకు 8:28", "దేవుని ప్రేమించువారికి, అనగా ఆయన సంకల్పము చొప్పున పిలువబడినవారికి, మేలుకలుగుటకై సమస్తమును సమకూడి జరుగుచున్నవని యెరుగుదుము.",
         "Romans 8:28", "And we know that all things work together for good to them that love God, to them who are the called according to his purpose."},
        {"కీర్తనలు 46:1", "దేవుడు మనకు ఆశ్రయమును దుర్గమునై యున్నాడు ఆపత్కాలములో ఆయన నమ్ముకొనదగిన సహాయకుడు.",
         "Psalm 46:1", "God is our refuge and strength, a very present help in trouble."},
        {"కీర్తనలు 119:105", "నీ వాక్యము నా పాదములకు దీపమును నా త్రోవకు వెలుగునై యున్నది.",
         "Psalm 119:105", "Thy word is a lamp unto my feet, and a light unto my path."},
        {"యెహోషువ 1:9", "నేను నీకు ఆజ్ఞ ఇచ్చియున్నాను గదా, నిబ్బరముగలిగి ధైర్యముగా నుండుము, దిగులుపడకుము జడియకుము. నీవు నడుచు మార్గమంతటిలో నీ దేవుడైన యెహోవా నీకు తోడైయుండును.",
         "Joshua 1:9", "Have not I commanded thee? Be strong and of a good courage; be not afraid, neither be thou dismayed: for the LORD thy God is with thee whithersoever thou goest."},
        {"1 యోహాను 1:9", "మన పాపములను మనము ఒప్పుకొనినయెడల, ఆయన నమ్మదగినవాడును నీతిమంతుడును గనుక ఆయన మన పాపములను క్షమించి సమస్త దుర్నీతినుండి మనలను పవిత్రులనుగా చేయును.",
         "1 John 1:9", "If we confess our sins, he is faithful and just to forgive us our sins, and to cleanse us from all unrighteousness."},
        {"మత్తయి 6:33", "కాబట్టి మీరు ఆయన రాజ్యమును నీతిని మొదట వెదకుడి; అప్పుడవన్నియు మీకనుగ్రహింపబడును.",
         "Matthew 6:33", "But seek ye first the kingdom of God, and his righteousness; and all these things shall be added unto you."},
        {"కీర్తనలు 37:5", "నీ మార్గమును యెహోవాకు అప్పగింపుము నీవు ఆయనను నమ్ముకొనుము ఆయన నీ కార్యము నెరవేర్చును.",
         "Psalm 37:5", "Commit thy way unto the LORD; trust also in him; and he shall bring it to pass."},
        {"యెషయా 40:31", "యెహోవాకొరకు ఎదురుచూచువారు నూతనబలము పొందుదురు వారు పక్షిరాజులవలె రెక్కలు చాపి పైకి ఎగురుదురు అలయక పరుగెత్తుదురు సొమ్మసిల్లక నడిచిపోవుదురు.",
         "Isaiah 40:31", "But they that wait upon the LORD shall renew their strength; they shall mount up with wings as eagles; they shall run, and not be weary; and they shall walk, and not faint."},
        {"ఫిలిప్పీయులకు 4:6", "దేనినిగూర్చియు చింతపడకుడి గాని ప్రతి విషయములోను ప్రార్థన విజ్ఞాపనములచేత కృతజ్ఞతాపూర్వకముగా మీ విన్నపములు దేవునికి తెలియజేయుడి.",
         "Philippians 4:6", "Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God."},
        {"ఫిలిప్పీయులకు 4:7", "అప్పుడు సమస్త జ్ఞానమునకు మించిన దేవుని సమాధానము యేసుక్రీస్తువలన మీ హృదయములకును మీ తలంపులకును కావలియుండును.",
         "Philippians 4:7", "And the peace of God, which passeth all understanding, shall keep your hearts and minds through Christ Jesus."},
        {"కీర్తనలు 121:1-2", "కొండలతట్టు నా కన్నులెత్తుచున్నాను నాకు సహాయము ఎక్కడనుండి వచ్చును? యెహోవావలననే నాకు సహాయము కలుగును ఆయన భూమ్యాకాశములను సృజించినవాడు.",
         "Psalm 121:1-2", "I will lift up mine eyes unto the hills, from whence cometh my help. My help cometh from the LORD, which made heaven and earth."},
        {"రోమీయులకు 6:23", "ఏలయనగా పాపమువలన వచ్చు జీతము మరణము, అయితే దేవుని కృపావరము మన ప్రభువైన క్రీస్తుయేసునందు నిత్యజీవము.",
         "Romans 6:23", "For the wages of sin is death; but the gift of God is eternal life through Jesus Christ our Lord."},
        {"ఎఫెసీయులకు 2:8", "మీరు విశ్వాసముద్వారా కృపచేతనే రక్షింపబడియున్నారు; ఇది మీవలన కలిగినది కాదు, దేవుని వరమే.",
         "Ephesians 2:8", "For by grace are ye saved through faith; and that not of yourselves: it is the gift of God."},
        {"2 కొరింథీయులకు 5:17", "కాగా ఎవడైనను క్రీస్తునందున్నయెడల వాడు నూతన సృష్టి; పాతవి గతించెను, ఇదిగో క్రొత్తవాయెను.",
         "2 Corinthians 5:17", "Therefore if any man be in Christ, he is a new creature: old things are passed away; behold, all things are become new."},
        {"హెబ్రీయులకు 11:1", "విశ్వాసమనునది నిరీక్షింపబడువాటియొక్క నిజ స్వరూపమును, అదృశ్యమైనవి యున్నవనుటకు రుజువునైయున్నది.",
         "Hebrews 11:1", "Now faith is the substance of things hoped for, the evidence of things not seen."},
        {"హెబ్రీయులకు 13:8", "యేసుక్రీస్తు నిన్న, నేడు, ఒక్కటేరీతిగా ఉన్నాడు; అవును యుగయుగములకును ఒక్కటే రీతిగా ఉండును.",
         "Hebrews 13:8", "Jesus Christ the same yesterday, and to day, and for ever."},
        {"కీర్తనలు 34:8", "యెహోవా ఉత్తముడని రుచి చూచి తెలిసికొనుడి ఆయనను ఆశ్రయించు నరుడు ధన్యుడు.",
         "Psalm 34:8", "O taste and see that the LORD is good: blessed is the man that trusteth in him."},
        {"విలాపవాక్యములు 3:22-23", "యెహోవా కృపగలవాడు మనము నిర్మూలము కాకుండుట ఆయన కృపయే. ఆయన వాత్సల్యత యెడతెగనిది అనుదినము నూతనముగా పుట్టుచుండును. నీవు ఎంతో నమ్మదగినవాడవు.",
         "Lamentations 3:22-23", "It is of the LORD's mercies that we are not consumed, because his compassions fail not. They are new every morning: great is thy faithfulness."},
        {"మత్తయి 5:14", "మీరు లోకమునకు వెలుగైయున్నారు. కొండమీద ఉండు పట్టణము మరుగైయుండనేరదు.",
         "Matthew 5:14", "Ye are the light of the world. A city that is set on an hill cannot be hid."},
        {"మత్తయి 5:8", "హృదయశుద్ధిగలవారు ధన్యులు; వారు దేవుని చూచెదరు.",
         "Matthew 5:8", "Blessed are the pure in heart: for they shall see God."},
        {"మత్తయి 5:9", "సమాధానపరచువారు ధన్యులు; వారు దేవుని కుమారులనబడుదురు.",
         "Matthew 5:9", "Blessed are the peacemakers: for they shall be called the children of God."},
        {"1 కొరింథీయులకు 13:4", "ప్రేమ దీర్ఘకాలము సహించును, దయ చూపించును. ప్రేమ మత్సరపడదు; ప్రేమ డంబముగా ప్రవర్తింపదు; అది ఉప్పొంగదు.",
         "1 Corinthians 13:4", "Charity suffereth long, and is kind; charity envieth not; charity vaunteth not itself, is not puffed up."},
        {"1 కొరింథీయులకు 13:13", "కాగా విశ్వాసము, నిరీక్షణ, ప్రేమ యీ మూడును నిలుచును; వీటిలో శ్రేష్ఠమైనది ప్రేమయే.",
         "1 Corinthians 13:13", "And now abideth faith, hope, charity, these three; but the greatest of these is charity."},
        {"1 యోహాను 4:8", "దేవుడు ప్రేమాస్వరూపి గనుక ప్రేమలేనివాడు దేవుని ఎరుగడు.",
         "1 John 4:8", "He that loveth not knoweth not God; for God is love."},
        {"1 యోహాను 4:19", "ఆయనే మొదట మనలను ప్రేమించెను గనుక మనము ప్రేమించుచున్నాము.",
         "1 John 4:19", "We love him, because he first loved us."},
        {"యోహాను 1:1", "ఆదియందు వాక్యముండెను, వాక్యము దేవునియొద్ద ఉండెను, వాక్యము దేవుడై యుండెను.",
         "John 1:1", "In the beginning was the Word, and the Word was with God, and the Word was God."},
        {"యోహాను 8:12", "మరల యేసు నేను లోకమునకు వెలుగును, నన్ను వెంబడించువాడు చీకటిలో నడువక జీవపు వెలుగుగలిగి యుండునని వారితో చెప్పెను.",
         "John 8:12", "Then spake Jesus again unto them, saying, I am the light of the world: he that followeth me shall not walk in darkness, but shall have the light of life."},
        {"యోహాను 10:11", "నేను గొఱ్ఱెలకు మంచి కాపరిని; మంచి కాపరి గొఱ్ఱెలకొరకు తన ప్రాణము పెట్టును.",
         "John 10:11", "I am the good shepherd: the good shepherd giveth his life for the sheep."},
        {"యోహాను 11:25", "అందుకు యేసు పునరుత్థానమును జీవమును నేనే; నాయందు విశ్వాసముంచువాడు చనిపోయినను బ్రదుకును.",
         "John 11:25", "Jesus said unto her, I am the resurrection, and the life: he that believeth in me, though he were dead, yet shall he live."},
        {"యోహాను 14:27", "శాంతి మీకనుగ్రహించి వెళ్లుచున్నాను; నా శాంతినే మీకనుగ్రహించుచున్నాను; లోకమిచ్చునట్టుగా నేను మీకనుగ్రహించుటలేదు; మీ హృదయమును కలవరపడనియ్యకుడి, వెరవనియ్యకుడి.",
         "John 14:27", "Peace I leave with you, my peace I give unto you: not as the world giveth, give I unto you. Let not your heart be troubled, neither let it be afraid."},
        {"యోహాను 15:5", "ద్రాక్షావల్లిని నేను, తీగెలు మీరు. ఎవడు నాయందు నిలిచియుండునో నేను ఎవనియందు నిలిచియుందునో వాడు బహుగా ఫలించును; నాకు వేరైయుండి మీరేమియు చేయలేరు.",
         "John 15:5", "I am the vine, ye are the branches: He that abideth in me, and I in him, the same bringeth forth much fruit: for without me ye can do nothing."},
        {"కీర్తనలు 27:1", "యెహోవా నాకు వెలుగును రక్షణయునైయున్నాడు నేను ఎవరికి భయపడుదును? యెహోవా నా ప్రాణదుర్గము ఎవరికి వెరతును?",
         "Psalm 27:1", "The LORD is my light and my salvation; whom shall I fear? the LORD is the strength of my life; of whom shall I be afraid?"},
        {"కీర్తనలు 91:1", "మహోన్నతుని చాటున నివసించువాడే సర్వశక్తుని నీడను విశ్రమించువాడు.",
         "Psalm 91:1", "He that dwelleth in the secret place of the most High shall abide under the shadow of the Almighty."},
        {"కీర్తనలు 118:24", "ఇది యెహోవా ఏర్పాటుచేసిన దినము దీనియందు మనము ఉత్సహించి సంతోషించెదము.",
         "Psalm 118:24", "This is the day which the LORD hath made; we will rejoice and be glad in it."},
        {"కీర్తనలు 55:22", "నీ భారము యెహోవామీద మోపుము ఆయనే నిన్ను ఆదుకొనును నీతిమంతులను ఆయన ఎన్నడును కదలనియ్యడు.",
         "Psalm 55:22", "Cast thy burden upon the LORD, and he shall sustain thee: he shall never suffer the righteous to be moved."},
        {"1 పేతురు 5:7", "ఆయన మిమ్మునుగూర్చి చింతించుచున్నాడు గనుక మీ చింత యావత్తు ఆయనమీద వేయుడి.",
         "1 Peter 5:7", "Casting all your care upon him; for he careth for you."},
        {"సామెతలు 1:7", "యెహోవాయందు భయభక్తులు కలిగియుండుటయే తెలివికి మూలము మూర్ఖులు జ్ఞానమును ఉపదేశమును తిరస్కరించుదురు.",
         "Proverbs 1:7", "The fear of the LORD is the beginning of knowledge: but fools despise wisdom and instruction."},
        {"యెషయా 26:3", "ఎవని మనస్సు నీమీద ఆనుకొనునో వానిని నీవు పూర్ణశాంతిగలవానిగా కాపాడుదువు. ఏలయనగా అతడు నీయందు విశ్వాసముంచియున్నాడు.",
         "Isaiah 26:3", "Thou wilt keep him in perfect peace, whose mind is stayed on thee: because he trusteth in thee."},
        {"మత్తయి 28:20", "ఇదిగో నేను యుగసమాప్తివరకు సదాకాలము మీతో కూడ ఉన్నాను.",
         "Matthew 28:20", "Lo, I am with you alway, even unto the end of the world. Amen."},
        {"గలతీయులకు 5:22-23", "అయితే ఆత్మ ఫలమేమనగా, ప్రేమ, సంతోషము, సమాధానము, దీర్ఘశాంతము, దయాళుత్వము, మంచితనము, విశ్వాసము, సాత్వికము, ఆశానిగ్రహము.",
         "Galatians 5:22-23", "But the fruit of the Spirit is love, joy, peace, longsuffering, gentleness, goodness, faith, meekness, temperance: against such there is no law."},
        {"రోమీయులకు 12:12", "నిరీక్షణగలవారై సంతోషించుచు, శ్రమలో ఓర్పుగలవారై, ప్రార్థనయందు పట్టుదల కలిగియుండుడి.",
         "Romans 12:12", "Rejoicing in hope; patient in tribulation; continuing instant in prayer."},
        {"1 థెస్సలొనీకయులకు 5:16-18", "ఎల్లప్పుడును సంతోషముగా ఉండుడి; యెడతెగక ప్రార్థనచేయుడి; ప్రతి విషయమునందును కృతజ్ఞతాస్తుతులు చెల్లించుడి. ఈలాగు చేయుట యేసుక్రీస్తునందు మీ విషయములో దేవుని చిత్తము.",
         "1 Thessalonians 5:16-18", "Rejoice evermore. Pray without ceasing. In every thing give thanks: for this is the will of God in Christ Jesus concerning you."},
        {"యాకోబు 1:5", "మీలో ఎవనికైనను జ్ఞానము కొదువగా ఉంటే అతడు దేవుని అడుగవలెను, అప్పుడది అతనికి అనుగ్రహింపబడును. ఆయన ఎవనిని గద్దింపక అందరికిని ధారాళముగా దయచేయువాడు.",
         "James 1:5", "If any of you lack wisdom, let him ask of God, that giveth to all men liberally, and upbraideth not; and it shall be given him."},
        {"యాకోబు 4:8", "దేవునియొద్దకు రండి, అప్పుడాయన మీయొద్దకు వచ్చును.",
         "James 4:8", "Draw nigh to God, and he will draw nigh to you."},
        {"ప్రకటన 3:20", "ఇదిగో నేను తలుపునొద్ద నిలుచుండి తట్టుచున్నాను. ఎవడైనను నా స్వరము విని తలుపుతీసినయెడల, నేను అతనియొద్దకు వచ్చి అతనితో నేనును, నాతో కూడ అతడును భోజనము చేయుదుము.",
         "Revelation 3:20", "Behold, I stand at the door, and knock: if any man hear my voice, and open the door, I will come in to him, and will sup with him, and he with me."},
        {"ప్రకటన 21:4", "ఆయన వారి కన్నుల ప్రతి బాష్పబిందువును తుడిచివేయును. మరణము ఇక ఉండదు, దుఃఖమైనను ఏడ్పైనను వేదనయైనను ఇక ఉండదు; మొదటి సంగతులు గతించిపోయెను.",
         "Revelation 21:4", "And God shall wipe away all tears from their eyes; and there shall be no more death, neither sorrow, nor crying, neither shall there be any more pain: for the former things are passed away."},
        {"ఆదికాండము 1:1", "ఆదియందు దేవుడు భూమ్యాకాశములను సృజించెను.",
         "Genesis 1:1", "In the beginning God created the heaven and the earth."},
        {"ద్వితీయోపదేశకాండము 31:6", "నిబ్బరముగలిగి ధైర్యముగా నుండుడి, భయపడకుడి, వారిని చూచి దిగులుపడకుడి; నీతోకూడ వచ్చువాడు నీ దేవుడైన యెహోవాయే; ఆయన నిన్ను విడువడు నిన్ను ఎడబాయడు.",
         "Deuteronomy 31:6", "Be strong and of a good courage, fear not, nor be afraid of them: for the LORD thy God, he it is that doth go with thee; he will not fail thee, nor forsake thee."},
        {"మీకా 6:8", "మనుష్యుడా, యేది ఉత్తమమో అది నీకు తెలియజేయబడియున్నది; న్యాయముగా నడుచుకొనుటయు, కనికరమును ప్రేమించుటయు, దీనమనస్సు కలిగి నీ దేవునియెదుట ప్రవర్తించుటయు, ఇంతే గదా యెహోవా నిన్నడుగుచున్నాడు.",
         "Micah 6:8", "He hath shewed thee, O man, what is good; and what doth the LORD require of thee, but to do justly, and to love mercy, and to walk humbly with thy God?"},
        {"రోమీయులకు 10:9", "అదేమనగా యేసు ప్రభువని నీ నోటితో ఒప్పుకొని, దేవుడు మృతులలోనుండి ఆయనను లేపెనని నీ హృదయమందు విశ్వసించినయెడల, నీవు రక్షింపబడుదువు.",
         "Romans 10:9", "That if thou shalt confess with thy mouth the Lord Jesus, and shalt believe in thine heart that God hath raised him from the dead, thou shalt be saved."},
        {"రోమీయులకు 5:8", "అయితే దేవుడు మనయెడల తన ప్రేమను వెల్లడిపరచుచున్నాడు; ఎట్లనగా మనమింకను పాపులమై యుండగానే క్రీస్తు మనకొరకు చనిపోయెను.",
         "Romans 5:8", "But God commendeth his love toward us, in that, while we were yet sinners, Christ died for us."},
        {"2 తిమోతికి 1:7", "దేవుడు మనకు శక్తియు ప్రేమయు ఇంద్రియనిగ్రహమునుగల ఆత్మనే యిచ్చెను గాని పిరికితనముగల ఆత్మనియ్యలేదు.",
         "2 Timothy 1:7", "For God hath not given us the spirit of fear; but of power, and of love, and of a sound mind."},
        {"కీర్తనలు 103:2", "నా ప్రాణమా, యెహోవాను సన్నుతించుము ఆయన చేసిన ఉపకారములలో దేనిని మరువకుము.",
         "Psalm 103:2", "Bless the LORD, O my soul, and forget not all his benefits."},
        {"కీర్తనలు 150:6", "సకల ప్రాణులు యెహోవాను స్తుతించుదురు గాక యెహోవాను స్తుతించుడి.",
         "Psalm 150:6", "Let every thing that hath breath praise the LORD. Praise ye the LORD."},
        {"మత్తయి 7:7", "అడుగుడి మీకియ్యబడును; వెదకుడి మీకు దొరకును; తట్టుడి మీకు తీయబడును.",
         "Matthew 7:7", "Ask, and it shall be given you; seek, and ye shall find; knock, and it shall be opened unto you."},
        {"కీర్తనలు 139:14", "నేను భీతియు ఆశ్చర్యమును పుట్టునట్లు విచిత్రముగా నిర్మింపబడియున్నాను. అందుకై నేను నీకు కృతజ్ఞతాస్తుతులు చెల్లించుచున్నాను.",
         "Psalm 139:14", "I will praise thee; for I am fearfully and wonderfully made: marvellous are thy works; and that my soul knoweth right well."},
        {"ప్రసంగి 3:1", "ప్రతిదానికి సమయము కలదు. ఆకాశముక్రింద ప్రతి ప్రయత్నమునకు సమయము కలదు.",
         "Ecclesiastes 3:1", "To every thing there is a season, and a time to every purpose under the heaven."},
    };

    /** Language choices stored in the settings. */
    public static final String LANG_BOTH = "both";
    public static final String LANG_TELUGU = "te";
    public static final String LANG_ENGLISH = "en";

    public static final String[] LANG_CODES = {LANG_BOTH, LANG_TELUGU, LANG_ENGLISH};
    public static final String[] LANG_LABELS = {
        "తెలుగు + English (KJV)",
        "తెలుగు మాత్రమే",
        "English only (KJV)",
    };

    private static final Random RANDOM = new Random();

    /** Returns a random verse index that differs from {@code previous} (when possible). */
    public static int randomIndex(int previous) {
        if (ALL.length < 2) return 0;
        int i;
        do {
            i = RANDOM.nextInt(ALL.length);
        } while (i == previous);
        return i;
    }

    public static String teluguReference(int i) { return ALL[i][0]; }
    public static String teluguText(int i) { return ALL[i][1]; }
    public static String englishReference(int i) { return ALL[i][2]; }
    public static String englishText(int i) { return ALL[i][3]; }

    /** Notification title, e.g. "యోహాను 3:16 · John 3:16". */
    public static String title(int i, String lang) {
        switch (lang) {
            case LANG_TELUGU: return teluguReference(i);
            case LANG_ENGLISH: return englishReference(i) + " (KJV)";
            default: return teluguReference(i) + " · " + englishReference(i);
        }
    }

    /** Verse text for the notification. */
    public static String body(int i, String lang) {
        switch (lang) {
            case LANG_TELUGU: return teluguText(i);
            case LANG_ENGLISH: return englishText(i);
            default: return teluguText(i) + "\n\n" + englishText(i);
        }
    }

    /** Text used when sharing a verse. */
    public static String shareText(int i, String lang) {
        String te = "\"" + teluguText(i) + "\"\n— " + teluguReference(i);
        String en = "\"" + englishText(i) + "\"\n— " + englishReference(i) + " (KJV)";
        switch (lang) {
            case LANG_TELUGU: return te;
            case LANG_ENGLISH: return en;
            default: return te + "\n\n" + en;
        }
    }
}
