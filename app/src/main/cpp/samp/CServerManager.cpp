#include "CServerManager.h"

#include <stdint.h>

const CServerInstance::CServerInstanceEncrypted g_sEncryptedAddresses[MAX_SERVERS] = {
	CServerInstance::create("5.182.4.101", 1, 20, 6345, false),	// основа
                  CServerInstance::create("5.182.4.101", 1, 20, 6345, false),	// release
	CServerInstance::create("5.182.4.101", 1, 20, 6345, false)
};

