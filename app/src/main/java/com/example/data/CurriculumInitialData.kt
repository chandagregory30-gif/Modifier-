package com.example.data

object CurriculumInitialData {

    fun getPrepopulatedLessons(): List<Lesson> {
        return listOf(
            Lesson(
                id = 1,
                title = "Traditional Zambian Instruments & Ceremonies",
                subject = "Music",
                grade = "Grade 10",
                chapter = "Unit 1.2",
                description = "Learn about the Silimba, Tonga Budima, and regional cultural dances.",
                content = """
                    Zambian traditional music is highly functional and deeply intertwined with social, spiritual, and ceremonial life. In the secondary school curriculum, we study the key instruments and ceremonies that form our national heritage.
                    
                    1. KEY INSTRUMENTS:
                    - SILIMBA: A traditional xylophone belonging to the Lozi people of Western Province. It features wooden keys of graded lengths suspended over dried calabashes (gourds) which act as resonators. The keys are struck with rubber-headed mallets.
                    - BUDIMA: Gourd flutes or trumpets used by the Valley Tonga people of Southern Province. They are played in ensembles during funerals or ceremonies, creating a dense, polyphonic horn sound.
                    - DRUMS: The heart of Zambian music. Examples include the Ichinyangu (large Bemba drum) and the Sukutu (long drums played in groups).
                    
                    2. CULTURAL CEREMONIES & DANCES:
                    - KUOMBOKA: The famous ceremony of the Lozi people celebrating the Litunga's (King's) move from the flooded plains to the higher ground. The royal barge, Nalikwanda, travels to the rhythm of the Maoma (royal drums).
                    - KALELA DANCE: A Bemba popular dance originating in Luapula Province, featuring dancers clad in smart, formal clothing dancing in a circle to fast-paced polyrhythmic drumming.
                    - INGOMA DANCE: A war dance of the Ngoni people of Eastern Province, honoring ancestral warriors with shields, animal skins, and strong, stomping choreography.
                """.trimIndent(),
                audioFileName = "kalindula_beat",
                duration = "1:48",
                isFeatured = true
            ),
            Lesson(
                id = 2,
                title = "Elements of Music & Pitch Notation",
                subject = "Music",
                grade = "Grade 10",
                chapter = "Unit 2.1",
                description = "Explore the building blocks of sound: Pitch, Rhythm, Dynamics, and notation.",
                content = """
                    All music across the world is built from the same core elements. Understanding these is vital for secondary school music exams:
                    
                    1. THE ELEMENTS OF MUSIC:
                    - PITCH: The highness or lowness of a sound, determined by the frequency of vibration.
                    - RHYTHM: The arrangement of sounds and silences in time. It includes beat (the pulse), meter (time signature), and tempo (speed).
                    - DYNAMICS: The volume of the music. We use Italian terms like Piano (soft), Forte (loud), Mezzo-forte (moderately loud), and Crescendo (gradually getting louder).
                    - TEMPO: The speed of the beat (e.g. Adagio: slow, Allegro: fast, Moderato: medium).
                    - TIMBRE: The unique sound quality or color of an instrument or voice (e.g., the bright sound of a flute vs the warm sound of a cello).
                    - TEXTURE: How many layers of sound are heard at once (e.g., Monophonic: a single melody, Polyphonic: multiple independent melodies, Homophonic: melody with chord accompaniment).
                    
                    2. THE TREBLE STAVE:
                    The musical stave consists of five lines and four spaces. The treble clef (G Clef) identifies the second line as G. 
                    - Line notes from bottom to top: E - G - B - D - F (Remember: 'Every Good Boy Deserves Favour')
                    - Space notes from bottom to top: F - A - C - E (Spells: 'FACE')
                """.trimIndent(),
                audioFileName = "classical_scale",
                duration = "2:30",
                isFeatured = false
            ),
            Lesson(
                id = 3,
                title = "Western Classical Periods: Baroque to Romantic",
                subject = "Music",
                grade = "Grade 11",
                chapter = "Unit 3.4",
                description = "Study Bach, Mozart, Beethoven, and key European musical historical eras.",
                content = """
                    Western music history is divided into clear stylistic periods. The ECZ curriculum focuses on the three main eras:
                    
                    1. THE BAROQUE PERIOD (1600 - 1750)
                    - Characteristics: Highly ornamental, complex polyphonic textures (multiple simultaneous melody lines), and the use of the Harpsichord.
                    - Key Composer: JOHANN SEBASTIAN BACH. Famous for his complex keyboard fugues and choral masterpieces.
                    
                    2. THE CLASSICAL PERIOD (1750 - 1820)
                    - Characteristics: Emphasis on clarity, symmetry, balance, and clean homophonic textures (melody with simple accompaniment). The piano replaced the harpsichord.
                    - Key Composer: WOLFGANG AMADEUS MOZART. A child prodigy who perfected the classical symphony, concerto, and opera formats with grace and proportion.
                    
                    3. THE ROMANTIC PERIOD (1820 - 1900)
                    - Characteristics: Intense emotional expression, larger orchestras, nationalistic themes, and adventurous harmonies.
                    - Key Composer: LUDWIG VAN BEETHOVEN. The bridge between the Classical and Romantic periods, who expanded symphonic forms to convey heroic struggles and personal drama.
                """.trimIndent(),
                audioFileName = "bach_minuet",
                duration = "1:52",
                isFeatured = false
            ),
            Lesson(
                id = 4,
                title = "The Golden Era of Zamrock & Kalindula",
                subject = "Music",
                grade = "Grade 12",
                chapter = "Unit 4.2",
                description = "Discover how 1970s Zambia fused psychedelic rock with traditional African rhythms.",
                content = """
                    Zambia has birthed legendary modern musical movements that have captured global interest. In Grade 12, we study the rise of Kalindula and Zamrock:
                    
                    1. THE ZAMROCK MOVEMENT (1970s):
                    During the post-independence era under President Kenneth Kaunda, a unique genre emerged. It fused heavy British psychedelic rock (like Jimi Hendrix and Deep Purple) with traditional African rhythms and social-political messages.
                    - Key Bands: WITCH (We Intend To Cause Havoc), Amanaz, Paul Ngozi and the Ngozi Family.
                    - Style: Gritty fuzz-guitars, heavy bass riffs, sung in a mix of English and local languages (Nyanja, Bemba) discussing life, struggle, and cultural identity.
                    
                    2. KALINDULA MUSIC:
                    A popular dance-music style originating in rural Zambia, which later became an urban sensation.
                    - Instruments: The Kalindula double-bass (a large homemade four-string bass instrument made from a hollowed wooden tub and animal hide), rhythm banjos, and electric guitars.
                    - Key Artists: PK Chishala, Shalawambe, Amayenge.
                    - Legacy: Kalindula is recognized by its fast-paced, bouncy 6/8 or 4/4 bass groove, and lyrics addressing social ills, respect for elders, and historical folklore.
                """.trimIndent(),
                audioFileName = "zamrock_groove",
                duration = "2:10",
                isFeatured = false
            ),
            Lesson(
                id = 5,
                title = "Biology: Cell Biology and Inheritance",
                subject = "Biology",
                grade = "Grade 11",
                chapter = "Chapter 4.1",
                description = "Learn about mitosis, plant vs animal cells, and Mendel's genetic laws.",
                content = """
                    Zambian Grade 11 Biology provides students with essential foundations in Cellular Biology and Genetics:
                    
                    1. CELL THEORY & STRUCTURE:
                    Cells are the basic structural and functional units of all living organisms.
                    - ANIMAL CELLS: Contain a Cell Membrane, Cytoplasm, Nucleus (holding DNA), Mitochondria (producing energy), and Ribosomes (protein synthesis).
                    - PLANT CELLS: In addition to the animal cell organelles, they have a rigid Cell Wall (made of cellulose), a large central Sap Vacuole, and Chloroplasts containing chlorophyll for photosynthesis.
                    
                    2. INTRO TO GENETICS:
                    Genetics is the study of heredity and variation.
                    - CHROMOSOMES: Thread-like structures inside the nucleus, composed of DNA. Humans have 46 chromosomes (23 pairs) in somatic cells.
                    - ALLELES: Alternative forms of a gene (e.g. Tall 'T' vs Short 't').
                    - DOMINANT VS RECESSIVE: A dominant allele (like 'T') masks the expression of a recessive allele (like 't'). A homozygous genotype has identical alleles (TT or tt), while a heterozygous genotype has different alleles (Tt).
                """.trimIndent(),
                audioFileName = "narration_cells",
                duration = "3:12",
                isFeatured = false
            ),
            Lesson(
                id = 6,
                title = "Civics: The Arms of Zambian Government",
                subject = "Civics",
                grade = "Grade 10",
                chapter = "Unit 2.2",
                description = "Study the democratic structure: Executive, Legislature, and Judiciary.",
                content = """
                    Civic Education helps Zambian youth understand their rights, responsibilities, and the mechanics of our constitutional democracy:
                    
                    1. STATE STRUCTURE OF ZAMBIA:
                    Zambia is a unitary democratic sovereign state. To prevent tyranny and promote accountability, the power of government is separated into three distinct arms:
                    
                    - THE EXECUTIVE: Comprises the President, Vice President, and the Cabinet of Ministers. Their role is to execute, enforce, and administer the laws of the country.
                    - THE LEGISLATURE (Parliament): Comprises the President (as a member in terms of assent) and the National Assembly (elected Members of Parliament). Their primary role is to debate, draft, and enact new laws, and approve the national budget.
                    - THE JUDICIARY: Comprises the court system (Constitutional Court, Supreme Court, High Court, Subordinate Courts, and Local Courts). Their role is to interpret the laws of Zambia, adjudicate disputes, and ensure the constitution is upheld impartially.
                    
                    2. RULE OF LAW:
                    The concept that every citizen, including lawmakers and leaders, is subject to the same laws. Nobody is above the law.
                """.trimIndent(),
                audioFileName = "narration_civics",
                duration = "2:50",
                isFeatured = false
            )
        )
    }

    fun getPrepopulatedQuestions(): List<QuizQuestion> {
        return listOf(
            QuizQuestion(
                subject = "Music",
                grade = "Grade 10",
                question = "Which traditional Zambian musical instrument is a Lozi xylophone featuring wooden keys suspended over dried calabash resonators?",
                optionA = "Budima",
                optionB = "Silimba",
                optionC = "Mitandaradi",
                optionD = "Ichinyangu",
                correctOption = 2,
                explanation = "The Silimba is the traditional xylophone of the Lozi people in Western Province. The keys are made from special resonant hardwood, and dried gourds (calabashes) are placed underneath to amplify the sound."
            ),
            QuizQuestion(
                subject = "Music",
                grade = "Grade 10",
                question = "On the Treble Stave (G Clef), what musical note is located on the second line from the bottom?",
                optionA = "E",
                optionB = "F",
                optionC = "G",
                optionD = "A",
                correctOption = 3,
                explanation = "The Treble Clef is also known as the G Clef because its spiral loops around the second line of the stave, designating it as the note G."
            ),
            QuizQuestion(
                subject = "Music",
                grade = "Grade 11",
                question = "Which musical period is characterized by highly complex polyphonic textures and the widespread use of the Harpsichord?",
                optionA = "Classical Period",
                optionB = "Romantic Period",
                optionC = "Baroque Period",
                optionD = "Modern Period",
                correctOption = 3,
                explanation = "The Baroque period (1600-1750), led by composers like J.S. Bach, is famous for dense polyphonic textures and the distinctive metallic tone of the harpsichord."
            ),
            QuizQuestion(
                subject = "Music",
                grade = "Grade 12",
                question = "What does the acronym W.I.T.C.H. stand for in the context of the 1970s Zamrock movement?",
                optionA = "We Intend To Cause Havoc",
                optionB = "Western Instruments Traditional Cultural Harmony",
                optionC = "Zambian Warriors In The Creative House",
                optionD = "We In Theory Create History",
                correctOption = 1,
                explanation = "WITCH, fronted by the legendary Emmanuel 'Jagari' Chanda, stands for 'We Intend To Cause Havoc'. They were the pioneering band of the Zamrock era."
            ),
            QuizQuestion(
                subject = "Music",
                grade = "Grade 12",
                question = "Which instrument acts as the prominent, bouncy rhythmic bass in a Kalindula band and is often made from a large hollow tub and animal hide?",
                optionA = "The Silimba",
                optionB = "The Budima horn",
                optionC = "The Kalindula double-bass",
                optionD = "The Sukutu drum",
                correctOption = 3,
                explanation = "The Kalindula bass is a large, single-string or four-string homemade double bass crafted from a wooden tub, animal skin, and wire, generating the bouncy low-frequency groove characteristic of the genre."
            ),
            QuizQuestion(
                subject = "Biology",
                grade = "Grade 11",
                question = "Which organelle is found exclusively in plant cells and contains chlorophyll for conducting photosynthesis?",
                optionA = "Mitochondria",
                optionB = "Ribosome",
                optionC = "Chloroplast",
                optionD = "Cell Membrane",
                correctOption = 3,
                explanation = "Chloroplasts are specialized green organelles containing chlorophyll. They capture light energy to synthesize glucose in plants, which animal cells cannot do."
            ),
            QuizQuestion(
                subject = "Civics",
                grade = "Grade 10",
                question = "Which arm of the Zambian Government has the primary constitutional mandate to debate and enact national laws?",
                optionA = "The Judiciary",
                optionB = "The Executive",
                optionC = "The Legislature (Parliament)",
                optionD = "The House of Chiefs",
                correctOption = 3,
                explanation = "The Legislature, which consists of the National Assembly and the President, is responsible for debating, drafting, and passing legislation."
            )
        )
    }
}
