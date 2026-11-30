USE lexora_db;
INSERT INTO lessons(instructor_id,title,subtitle,description,language,proficiency_level,theme,reading_minutes,content_type,content,cultural_note,approval_status)
SELECT NULL,'The Lantern Seller of Lyon','A tiny light can change the shape of a street.','A beginner reading about a lantern seller and the French word for light.','French','BEGINNER','Folktales & Everyday Life',5,'READING',
'À Lyon, la ville devient dorée quand le soleil se couche.\n\nUn vieux marchand allume une petite lanterne devant sa boutique. Une enfant s’arrête et demande : « Pourquoi allumez-vous une lumière si petite ? »\n\nLe marchand sourit. « Pour que quelqu’un trouve son chemin. »\n\nL’enfant regarde la rue. La lanterne ne chasse pas toute la nuit, mais elle éclaire les prochains pas.',
'This fictional passage uses light as a metaphor for guidance. Lyon is a historic French city known for its old streets and cultural heritage.','APPROVED'
WHERE NOT EXISTS(SELECT 1 FROM lessons WHERE title='The Lantern Seller of Lyon');
INSERT INTO lessons(instructor_id,title,subtitle,description,language,proficiency_level,theme,reading_minutes,content_type,content,cultural_note,approval_status)
SELECT NULL,'A Cup of Chai','Hospitality in a familiar ritual.','A short English reading about how a cup of tea can make room for conversation.','English','BEGINNER','Rituals & Daily Life',4,'READING',
'The rain began just before dusk. At the doorway, a neighbour lifted a kettle and asked, “Will you stay for a cup of chai?”\n\nThe question was small, but it made room for a story. One cup became two; a hurried evening softened into conversation.',
'Chai is a word related to tea across several languages. Tea rituals vary by region, family, and occasion; this is a fictional scene, not a universal rule.','APPROVED'
WHERE NOT EXISTS(SELECT 1 FROM lessons WHERE title='A Cup of Chai');
INSERT INTO vocabulary(lesson_id,word,translation,pronunciation,usage_example)
SELECT lesson_id,'la lumière','light','lah loo-MYEHR','La lumière est douce.' FROM lessons WHERE title='The Lantern Seller of Lyon'
ON DUPLICATE KEY UPDATE translation=VALUES(translation);
INSERT INTO vocabulary(lesson_id,word,translation,pronunciation,usage_example)
SELECT lesson_id,'la rue','the street','lah roo','La rue est calme.' FROM lessons WHERE title='The Lantern Seller of Lyon'
ON DUPLICATE KEY UPDATE translation=VALUES(translation);
INSERT INTO vocabulary(lesson_id,word,translation,pronunciation,usage_example)
SELECT lesson_id,'un marchand','a seller / merchant','uhn mar-SHAHN','Le marchand sourit.' FROM lessons WHERE title='The Lantern Seller of Lyon'
ON DUPLICATE KEY UPDATE translation=VALUES(translation);
INSERT INTO quizzes(lesson_id,title) SELECT lesson_id,'Reading check: The Lantern Seller' FROM lessons WHERE title='The Lantern Seller of Lyon'
ON DUPLICATE KEY UPDATE title=VALUES(title);
INSERT INTO questions(quiz_id,question_text,option_a,option_b,option_c,option_d,correct_option,explanation)
SELECT q.quiz_id,'What does “la lumière” mean?','The street','Light','The seller','The evening','B','“La lumière” means “light” in French.'
FROM quizzes q JOIN lessons l ON l.lesson_id=q.lesson_id WHERE l.title='The Lantern Seller of Lyon'
AND NOT EXISTS(SELECT 1 FROM questions WHERE quiz_id=q.quiz_id AND question_text='What does “la lumière” mean?');
INSERT INTO questions(quiz_id,question_text,option_a,option_b,option_c,option_d,correct_option,explanation)
SELECT q.quiz_id,'Why does the merchant light the lantern?','To decorate a festival','To close the shop','To help someone find their way','To scare away birds','C','The story says the lantern helps someone find their way.'
FROM quizzes q JOIN lessons l ON l.lesson_id=q.lesson_id WHERE l.title='The Lantern Seller of Lyon'
AND NOT EXISTS(SELECT 1 FROM questions WHERE quiz_id=q.quiz_id AND question_text='Why does the merchant light the lantern?');

INSERT INTO vocabulary(lesson_id,word,translation,pronunciation,usage_example)
SELECT lesson_id,'dusk','the time just before night','duhsk','The rain began just before dusk.' FROM lessons WHERE title='A Cup of Chai'
ON DUPLICATE KEY UPDATE translation=VALUES(translation);
INSERT INTO vocabulary(lesson_id,word,translation,pronunciation,usage_example)
SELECT lesson_id,'kettle','a container used to boil water','KET-uhl','A neighbour lifted a kettle.' FROM lessons WHERE title='A Cup of Chai'
ON DUPLICATE KEY UPDATE translation=VALUES(translation);

INSERT INTO quizzes(lesson_id,title)
SELECT lesson_id,'Reading check: A Cup of Chai' FROM lessons WHERE title='A Cup of Chai'
ON DUPLICATE KEY UPDATE title=VALUES(title);
INSERT INTO questions(quiz_id,question_text,option_a,option_b,option_c,option_d,correct_option,explanation)
SELECT q.quiz_id,'When did the rain begin?','At noon','Just before dusk','At dawn','After midnight','B','The opening sentence places the rain just before dusk.'
FROM quizzes q JOIN lessons l ON l.lesson_id=q.lesson_id WHERE l.title='A Cup of Chai'
AND NOT EXISTS(SELECT 1 FROM questions WHERE quiz_id=q.quiz_id AND question_text='When did the rain begin?');
INSERT INTO questions(quiz_id,question_text,option_a,option_b,option_c,option_d,correct_option,explanation)
SELECT q.quiz_id,'What did the invitation lead to?','A walk in the rain','A trip to the market','A conversation over tea','A lesson about cooking','C','The evening slowed down as the neighbours talked over tea.'
FROM quizzes q JOIN lessons l ON l.lesson_id=q.lesson_id WHERE l.title='A Cup of Chai'
AND NOT EXISTS(SELECT 1 FROM questions WHERE quiz_id=q.quiz_id AND question_text='What did the invitation lead to?');

-- Paragraph numbers follow the blank-line breaks in the story.
INSERT INTO paragraph_help(lesson_id,paragraph_number,english_text)
SELECT l.lesson_id, p.paragraph_number, p.english_text
FROM lessons l
JOIN (
    SELECT 1 AS paragraph_number, 'In Lyon, the city turns golden when the sun sets.' AS english_text
    UNION ALL SELECT 2, 'An old merchant lights a small lantern in front of his shop. A child stops and asks, “Why are you lighting such a small light?”'
    UNION ALL SELECT 3, 'The merchant smiles. “So that someone can find their way.”'
    UNION ALL SELECT 4, 'The child looks at the street. The lantern cannot drive away the whole night, but it lights the next few steps.'
) p ON l.title='The Lantern Seller of Lyon'
ON DUPLICATE KEY UPDATE english_text=VALUES(english_text);

INSERT INTO vocabulary(lesson_id,word,translation,usage_example)
SELECT l.lesson_id, v.word, v.translation, v.example_text
FROM lessons l
JOIN (
    SELECT 'The Lantern Seller of Lyon' AS lesson_title, 'la ville' AS word, 'the city' AS translation, 'La ville devient dorée.' AS example_text
    UNION ALL SELECT 'The Lantern Seller of Lyon','dorée','golden','La ville devient dorée.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','le soleil se couche','the sun sets','La ville devient dorée quand le soleil se couche.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','marchand','merchant or seller','Le marchand sourit.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','allume','lights or turns on','Le marchand allume une lanterne.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','lanterne','lantern','La lanterne éclaire les prochains pas.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','devant','in front of','La lanterne est devant la boutique.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','boutique','shop','Le marchand est devant sa boutique.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','s’arrête','stops','Une enfant s’arrête.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','demande','asks','Une enfant s’arrête et demande pourquoi.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','une lumière','a light','Pourquoi allumez-vous une lumière si petite ?'
    UNION ALL SELECT 'The Lantern Seller of Lyon','sourit','smiles','Le marchand sourit.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','son chemin','their way or path','Quelqu’un trouve son chemin.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','éclaire','lights up','La lanterne éclaire les prochains pas.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','les prochains pas','the next few steps','Elle éclaire les prochains pas.'
    UNION ALL SELECT 'A Cup of Chai','doorway','the opening where a door is fitted','The neighbour stood at the doorway.'
    UNION ALL SELECT 'A Cup of Chai','neighbour','a person who lives nearby','A neighbour offered me some tea.'
    UNION ALL SELECT 'A Cup of Chai','chai','tea, often spiced milk tea in this context','Would you like a cup of chai?'
    UNION ALL SELECT 'A Cup of Chai','made room for','created time or space for something','The invitation made room for a story.'
    UNION ALL SELECT 'A Cup of Chai','hurried','rushed or done quickly','It had been a hurried evening.'
    UNION ALL SELECT 'A Cup of Chai','softened','became calmer or less tense in this context','The evening softened into conversation.'
) v ON v.lesson_title=l.title
ON DUPLICATE KEY UPDATE translation=VALUES(translation),usage_example=VALUES(usage_example);

INSERT INTO questions(quiz_id,question_text,option_a,option_b,option_c,option_d,correct_option,explanation)
SELECT q.quiz_id, n.prompt, n.option_a, n.option_b, n.option_c, n.option_d, n.answer, n.explanation
FROM quizzes q
JOIN lessons l ON l.lesson_id = q.lesson_id
JOIN (
    SELECT 'The Lantern Seller of Lyon' AS lesson_title, 'When does the city turn golden?' AS prompt,
        'When the sun sets' AS option_a,'When the shop opens' AS option_b,'At midday' AS option_c,'When it rains' AS option_d,
        'A' AS answer,'“Quand le soleil se couche” means “when the sun sets”.' AS explanation
    UNION ALL SELECT 'The Lantern Seller of Lyon','Where does the merchant put the light?','Inside his house','Behind the shop','In front of his shop','In a market stall','C','“Devant sa boutique” means “in front of his shop”.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','What does “s’arrête” describe the child doing?','Leaving','Stopping','Laughing','Looking up','B','“Une enfant s’arrête” means “A child stops”.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','What does the lantern actually light up?','The entire city','Only the inside of the shop','The whole night sky','The next few steps','D','The final sentence contrasts the whole night with the small area the lantern lights.'
    UNION ALL SELECT 'The Lantern Seller of Lyon','Which idea best fits the ending?','A little help can be enough to keep going','Every street needs a bright lamp','The child wants to sell lanterns','The merchant dislikes the night','A','The small light gives enough guidance for the next few steps.'
    UNION ALL SELECT 'A Cup of Chai','Where was the neighbour when making the invitation?','At the market','At the doorway','In the garden','On a bus','B','The opening paragraph places the neighbour at the doorway.'
    UNION ALL SELECT 'A Cup of Chai','What was the neighbour holding?','A book','An umbrella','A lantern','A kettle','D','The text says the neighbour lifted a kettle.'
    UNION ALL SELECT 'A Cup of Chai','What does “made room for a story” mean here?','Made time to talk','Cleared a room of furniture','Bought a larger house','Wrote a new book','A','The invitation creates an opportunity to share a story.'
    UNION ALL SELECT 'A Cup of Chai','What does “a hurried evening softened” suggest?','It got colder','It became noisier','It became calmer','It ended earlier','C','The evening shifts from rushing to unhurried conversation.'
    UNION ALL SELECT 'A Cup of Chai','Which idea best fits the story?','Rain makes conversation impossible','A small invitation can bring people together','Tea is always served in two cups','Neighbours never stop to talk','B','The offer of tea gives the characters a chance to slow down and talk.'
) n ON n.lesson_title = l.title
WHERE NOT EXISTS (SELECT 1 FROM questions existing WHERE existing.quiz_id=q.quiz_id AND existing.question_text=n.prompt);
