#pragma once

// raknet
#include "../vendor/raknet/RakClientInterface.h"
#include "../vendor/raknet/RakNetworkFactory.h"
#include "../vendor/raknet/PacketEnumerations.h"
#include "../vendor/raknet/StringCompressor.h"

#include "localplayer.h"
#include "localplayer.h"
#include "remoteplayer.h"
#include "playerpool.h"
#include "vehiclepool.h"
#include "gangzonepool.h"
#include "objectpool.h"
#include "pickuppool.h"
#include "textlabelpool.h"
#include "streampool.h"
#include "CActorPool.h"

#define GAMESTATE_WAIT_CONNECT  9
#define GAMESTATE_CONNECTING    13
#define GAMESTATE_AWAIT_JOIN    15
#define GAMESTATE_CONNECTED     14
#define GAMESTATE_RESTARTING    18
#define GAMESTATE_NONE        0
#define GAMESTATE_DISCONNECTED  4

#define NETMODE_ONFOOT_SENDRATE 30
#define NETMODE_INCAR_SENDRATE  30
#define NETMODE_FIRING_SENDRATE 30
#define NETMODE_SEND_MULTIPLIER 2

#define INVALID_PLAYER_ID 0xFFFF
#define INVALID_VEHICLE_ID 0xFFFF

#define AUTH_SALT "Hnerny41dsR5weVV"


// =======================================================
// 📦 Packet 251: Основные RPC (UI, Игры, Инвентарь, Медицина)
// =======================================================

// --- [ 1. Общие UI и Настройки ] ---
#define RPC_TOGGLE_HUD_ELEMENT          1
#define RPC_OPEN_SETTINGS               15
#define RPC_TOGGLE_GPS_INFO             18
#define RPC_TOGGLE_GREENZONE            19
#define RPC_TOGGLE_ACCESSORIES_MENU     40
#define RPC_TOGGLE_CLOTHING_MENU        41
#define RPC_SHOW_ACTION_LABEL           26
#define RPC_SHOW_TARGET_LABEL           27
#define RPC_SHOW_SALARY                 62
#define RPC_TOGGLE_SPECIALS             2001 // (Packet 253)

// --- [ 2. Голосовая связь и Телефония ] ---
#define RPC_VOICE_CALL_REQUEST          120
#define RPC_REANIM_PROMPT               121
#define RPC_OPEN_CALL_CONTACT_SCREEN    123
#define RPC_VOICE_CALL_ACCEPT           126
#define RPC_VOICE_CALL_CONNECTED        127
#define RPC_VOICE_CALL_FINISHED         128
#define RPC_PHONEBOOK_RESOLVE_RESULT    129  // Server -> Client
#define RPC_PHONEBOOK_RESOLVE_REQUEST   130  // Client -> Server

// --- [ 3. Медицина и Смерть ] ---
#define RPC_MEDICINE_GAME               85   // Общий RPC для старой / новой медицины
#define RPC_MED_GAME                    64   // Возможно, старый RPC?
#define RPC_MEDICINE_RESULT             83   // Неудача
#define RPC_MEDICINE_RESULT_SUCCESS     86   // Успех (Я предполагаю, что 86 - успех, а 83 - неудача)
#define RPC_DEATH_SCREEN_SHOW           87
#define RPC_DEATH_SCREEN_HIDE           124
#define INVALID_REANIM_TARGET           84
#define RPC_MEDBOOK                     131  // Server -> Client: Показать медкарту (JSON)
#define RPC_MEDBOOK_SKIN                132  // Server -> Client: Рендер скина в медкарте
#define RPC_LICENSE_LIST                147  // Server -> Client: Показать список лицензий (JSON) ❗ НОВОЕ
#define RPC_LICENSE_LIST_CLOSE          148  // Client -> Server: Закрыть список лицензий ❗ НОВОЕ

// --- [ 4. Инвентарь и Экономика ] ---
#define RPC_ITEM_MATRIX                 49
#define RPC_INVENTAR_SHOWHIDE           50
#define RPC_MATRIX_CLICK                53
#define RPC_INVENTAR_BUTTONS            54
#define RPC_INVENTAR_CARRYNG            55
#define RPC_ITEM_ACTIVETOGGLE           56
#define RPC_SET_MONEY                   66   // Обновление баланса
#define RPC_UPDATE_SATIETY              69   // Обновление сытости
#define RPC_SHOW_DONATE                 70
#define RPC_DAILY_REWARDS               67

// --- [ 5. Игры, Работы и Карьера ] ---
#define RPC_TOGGLE_SAMWILL_GAME         20
#define RPC_SHOW_FACTORY_GAME           28
#define RPC_SHOW_MINING_GAME            29
#define RPC_SHOW_TD_BUS                 30
#define RPC_SHOW_OILGAME                33
#define RPC_SHOW_ARMY_GAME              45

// --- [ 6. Транспорт и Тюнинг ] ---
#define RPC_CUSTOM_COMPONENT            10
#define RPC_CUSTOM_HANDLING             11
#define RPC_CUSTOM_VISUALS              13
#define RPC_CUSTOM_HANDLING_DEFAULTS    14
#define RPC_CUSTOM_SET_FUEL             16
#define RPC_CUSTOM_SET_LEVEL            17
#define RPC_TURN_SIGNAL                 47
#define RPC_SET_NEON                    81

// --- [ 7. Магазины и Казино ] ---
#define RPC_CASINO_LUCKY_WHEEL_MENU     32
#define RPC_SHOW_DICE_TABLE             31
#define RPC_SHOW_CASINO_BUY_CHIP        34
#define RPC_UPDATE_BACCARAT             65
#define RPC_SHOW_AUTOSHOP               35
#define RPC_UPDATE_AUTOSHOP             36
#define RPC_CLICK_AUTOSHOP              37
#define RPC_FUELSTATION_BUY             380
#define RPC_FUELSTATION_SEND            39
#define RPC_SHOPSTORE_BUTTON            42
#define RPC_GUNSTORE_TOGGLE             43
#define RPC_GUNSTORETOGGLESEND          44
#define RPC_SHOW_CONTEINER_AUC          58

// --- [ 8. Разное и Техническое ] ---
#define RPC_TOGGLE_CHOOSE_SPAWN         (2) // (Packet 253)
#define RPC_STREAM_CREATE               2
#define RPC_STREAM_POS                  3
#define RPC_STREAM_DESTROY              4
#define RPC_STREAM_INDIVIDUAL           5
#define RPC_STREAM_VOLUME               6
#define RPC_STREAM_ISENABLED            7
#define RPC_OPEN_LINK                   8
#define RPC_TIMEOUT_CHAT                9
#define RPC_KILL_LIST                   21
#define RPC_CLEAR_KILL_LIST             22
#define RPC_DUELS_SHOW_KILL_LEFT        23
#define RPC_DUELS_SHOW_LOCAL_TOP        24
#define RPC_DUELS_SHOW_LOCAL_STAT       25
#define RPC_CHECK_CLIENT                46
#define RPC_PRE_DEATH                   48
#define RPC_MAFIA_WAR                   52
#define RPC_VIBRATE                     59
#define RPC_RESTORE_PASS                60
#define RPC_SEND_BUFFER                 61
#define RPC_ADMIN_RECON                 63
#define RPC_TECH_INSPECT                68
#define PRC_AUTHORIZATION               73
#define RPC_PASSPORT                    74
#define RPC_MVD_ID                      80
#define RPC_SV_BB_PLAY_AT_POS           110
#define RPC_SV_BB_STOP                  111

// --- [ 9. Планшет (BlackBox) ] ---
#define RPC_BB_SHOW_TABLET              100
#define RPC_BB_PLACE                    101
#define RPC_BB_PLAY                     102
#define RPC_BB_STOP                     103
#define RPC_BB_PICKUP                   104
#define RPC_MINIMAP_SCAN_GAME         155
#define RPC_MINIMAP_SCAN_RESULT_FAIL  156
#define RPC_MINIMAP_SCAN_RESULT_SUCCESS 157

// =======================================================
// 📦 Packet 253: Дополнительные RPC (Значки, Семьи, Статистика)
// =======================================================

#define RPC_BADGES_QUERY                201
#define RPC_BADGES_ANSWER               202
#define RPC_STATISTIC_USER              205
#define RPC_FAMILY_MENU                 206
#define RPC_FAMILY_ACTION_MENU          207

// other
//#define RPC_CUSTOM_ACTOR_PUT_IN_VEH 0x20
//#define RPC_CUSTOM_ACTOR_REMOVE_VEH 0x21
//#define RPC_CUSTOM_ACTOR_ADD_ADDITIONAL 0x22

class CNetGame
{
public:
	CNetGame(const char* szHostOrIp, int iPort, const char* szPlayerName, const char* szPass);
	~CNetGame();

	void Process();

	CPlayerPool* GetPlayerPool() { return m_pPlayerPool; }
	CVehiclePool* GetVehiclePool() { return m_pVehiclePool; }
	CObjectPool* GetObjectPool() { return m_pObjectPool; }
	CPickupPool* GetPickupPool() { return m_pPickupPool; }
	CGangZonePool* GetGangZonePool() { return m_pGangZonePool; }
	CText3DLabelsPool* GetLabelPool() { return m_pLabelPool; }
	CStreamPool* GetStreamPool() { return m_pStreamPool; }
	CActorPool* GetActorPool() { return m_pActorPool; }
	RakClientInterface* GetRakClient() { return m_pRakClient; };
    CStreamPool* GetStreamPool() const { return m_pStreamPool; }
    static void packetPassport(Packet* p);
    static void packetBADGES_ANSWER(Packet* p);

    int GetGameState() { return m_iGameState; }
	void SetGameState(int iGameState) { m_iGameState = iGameState; }

	void ResetVehiclePool();
	void ResetObjectPool();
	void ResetPickupPool();
	void ResetGangZonePool();
	void ResetLabelPool();
	void ResetActorPool();
	void ShutDownForGameRestart();

	void SendChatMessage(const char* szMsg);
	void SendChatCommand(const char* szMsg);
	void SendCustomPacket(uint8_t packet, uint8_t RPC, uint8_t Quantity);
	void SendCustomPacketFuelData(uint8_t packet, uint8_t RPC, uint8_t fueltype, uint32_t fuel);
//	void SendCheckClientPacket(const char password[]);

	void SetMapIcon(uint8_t byteIndex, float fX, float fY, float fZ, uint8_t byteIcon, int iColor, int style);
	void DisableMapIcon(uint8_t byteIndex);

	void UpdatePlayerScoresAndPings();

	RakClientInterface* m_pRakClient;
private:
	CPlayerPool*		m_pPlayerPool;
	CVehiclePool*		m_pVehiclePool;
	CObjectPool*		m_pObjectPool;
	CPickupPool* 		m_pPickupPool;
	CGangZonePool*		m_pGangZonePool;
	CText3DLabelsPool*	m_pLabelPool;
	CStreamPool*		m_pStreamPool;
	CActorPool*			m_pActorPool;
	int					m_iGameState;
	uint32_t			m_dwLastConnectAttempt;

	uint32_t			m_dwMapIcons[100];

	void UpdateNetwork();
	void packetAuthKey(Packet *pkt);
	void Packet_DisconnectionNotification(Packet *p);
	void Packet_ConnectionLost(Packet *p);
	void Packet_ConnectionSucceeded(Packet *p);
	void Packet_PlayerSync(Packet* pkt);
	void Packet_VehicleSync(Packet* pkt);
	void Packet_PassengerSync(Packet* pkt);
	void Packet_MarkersSync(Packet* pkt);
	void Packet_AimSync(Packet* p);
	void Packet_BulletSync(Packet* pkt);
	void Packet_TrailerSync(Packet* p);
	void Packet_CustomRPC(Packet* p);
	void Packet_SpecialCustomRPC(Packet* p);

public:
	char m_szHostName[0xFF];
	char m_szHostOrIp[0x7F];
	int m_iPort;

	bool		m_GreenZoneState;
	bool		m_bZoneNames;
	bool		m_bUseCJWalk;
	bool		m_bAllowWeapons;
	bool		m_bLimitGlobalChatRadius;
	float		m_fGlobalChatRadius;
	float 		m_fNameTagDrawDistance;
	bool		m_bDisableEnterExits;
	bool		m_bNameTagLOS;
	bool		m_bManualVehicleEngineAndLight;
	int 		m_iSpawnsAvailable;
	bool 		m_bShowPlayerTags;
	int 		m_iShowPlayerMarkers;
	uint8_t		m_byteWorldTime;
	uint8_t		m_byteWorldMinute;
	uint8_t		m_byteWeather;

	uint8_t* m_bChecked;

	float 		m_fGravity;
	int 		m_iDeathDropMoney;
	bool 		m_bInstagib;
	int 		m_iLagCompensation;
	int 		m_iVehicleFriendlyFire;
    static void Packet_FurnitureFactory(Packet* p);

	static void packetMafiaWar(Packet *p);

	static void packetInventoryToggle(Packet *p);

    static void packetInventoryUpdateItem(Packet *p);
	static void packetInventoryUpdateCarryng(Packet *p);

	static void packetInventoryItemActive(Packet *p);

	static void packetCasinoChip(Packet *p);

    static void packetAucContainer(Packet *p);

	static void packetSalary(Packet *p);

	static void packetAdminRecon(Packet *p);

	void packetPreDeath(Packet *p);

	static void packetMedGame(Packet *p);

	static void packetCasinoBaccarat(Packet *p);

    static void packetKillList(Packet *p);

	static void packetDuelsKillsLeft(Packet *p);

	static void packetDailyRewards(Packet *p);

	static void packetNotification(Packet *p);

	static void packetTechInspect(Packet *p);

	static void packetUpdateSatiety(Packet *p);

	static void packetShowDonat(Packet *p);

    void SendLoginPacket(const char *password);


    void SendRegisterPacket(char *password, char *mail, uint8_t sex, uint8_t age, uint32_t skinid);

    void SendRegisterSkinPacket(uint32_t skinId);
};

extern CNetGame *pNetGame;

