struct RPLModule;

void GamePatch_scan();
bool GamePatch_IsNonReturnFunction(uint32 hleIndex);
void GamePatch_NotifyModuleLoaded(const RPLModule* rpl);