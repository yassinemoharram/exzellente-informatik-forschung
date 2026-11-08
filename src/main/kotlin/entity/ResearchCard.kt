package entity

/** Die eigentliche Karte: Eine Karte verfügt über ein Forschungsgebiet
 * und ein Forschungsthema (eine Zahl und das Symbol)*/
data class ResearchCard(val suit: ResearchArea, val value: ResearchTopic)