/*
 * Copyright (C) 2020 FVA GmbH
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License.  You may obtain a copy
 * of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */
package info.rexs.upgrade.upgraders;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import info.rexs.model.RexsModel;
import info.rexs.schema.constants.RexsVersion;
import info.rexs.schema.constants.standard.RexsStandardVersions;
import info.rexs.upgrade.RexsUpgradeException;

/**
 * This class provides the REXS version upgraders of all available REXS versions (REXS standard and own).
 * <p>
 * Since REXS is freely expandable, you can also add your own upgraders using the method {@link #register(RexsVersion, RexsVersion, ModelUpgrader)}.
 *
 * @author FVA GmbH
 */
public class UpgradeResolver {

	/** The singleton instance of this class. */
	private static UpgradeResolver instance = null;

	/** An internal index with all registered upgraders (REXS standard and own) for quick access. [toVersion -> fromVersion -> upgrader] */
	private Map<RexsVersion, Map<RexsVersion, ModelUpgrader>> registeredUpgraders = new HashMap<>();

	private UpgradeResolver() {
		register(RexsStandardVersions.V1_0, RexsStandardVersions.V1_1, new ModelUpgrader() {
			@Override
			public ModelUpgraderResult upgrade(RexsModel rexsModel, boolean strictMode) throws RexsUpgradeException {
				ModelUpgraderV10toV11 upgrader = new ModelUpgraderV10toV11(rexsModel, strictMode);
				return upgrader.doupgrade();
			}
		});

		register(RexsStandardVersions.V1_1, RexsStandardVersions.V1_2, new ModelUpgrader() {
			@Override
			public ModelUpgraderResult upgrade(RexsModel rexsModel, boolean strictMode) throws RexsUpgradeException {
				ModelUpgraderV11toV12 upgrader = new ModelUpgraderV11toV12(rexsModel, strictMode);
				return upgrader.doupgrade();
			}
		});

		register(RexsStandardVersions.V1_2, RexsStandardVersions.V1_3, new ModelUpgrader() {
			@Override
			public ModelUpgraderResult upgrade(RexsModel rexsModel, boolean strictMode) throws RexsUpgradeException {
				ModelUpgraderV12toV13 upgrader = new ModelUpgraderV12toV13(rexsModel, strictMode);
				return upgrader.doupgrade();
			}
		});

		register(RexsStandardVersions.V1_3, RexsStandardVersions.V1_4, new ModelUpgrader() {
			@Override
			public ModelUpgraderResult upgrade(RexsModel rexsModel, boolean strictMode) throws RexsUpgradeException {
				ModelUpgraderV13toV14 upgrader = new ModelUpgraderV13toV14(rexsModel, strictMode);
				return upgrader.doupgrade();
			}
		});

		register(RexsStandardVersions.V1_4, RexsStandardVersions.V1_5, new ModelUpgrader() {
			@Override
			public ModelUpgraderResult upgrade(RexsModel rexsModel, boolean strictMode) throws RexsUpgradeException {
				ModelUpgraderV14toV15 upgrader = new ModelUpgraderV14toV15(rexsModel, strictMode);
				return upgrader.doupgrade();
			}
		});

		register(RexsStandardVersions.V1_5, RexsStandardVersions.V1_6, new ModelUpgrader() {
			@Override
			public ModelUpgraderResult upgrade(RexsModel rexsModel, boolean strictMode) throws RexsUpgradeException {
				ModelUpgraderV15toV16 upgrader = new ModelUpgraderV15toV16(rexsModel, strictMode);
				return upgrader.doupgrade();
			}
		});

		register(RexsStandardVersions.V1_6, RexsStandardVersions.V1_7, new ModelUpgrader() {
			@Override
			public ModelUpgraderResult upgrade(RexsModel rexsModel, boolean strictMode) throws RexsUpgradeException {
				ModelUpgraderV16toV17 upgrader = new ModelUpgraderV16toV17(rexsModel, strictMode);
				return upgrader.doupgrade();
			}
		});

		register(RexsStandardVersions.V1_7, RexsStandardVersions.V2_0_0, new ModelUpgrader() {
			@Override
			public ModelUpgraderResult upgrade(RexsModel rexsModel, boolean strictMode) throws RexsUpgradeException {
				ModelUpgraderV17toV20 upgrader = new ModelUpgraderV17toV20(rexsModel, strictMode);
				return upgrader.doupgrade();
			}
		});

		register(RexsStandardVersions.V2_0_0, RexsStandardVersions.V2_1_0, new ModelUpgrader() {
			@Override
			public ModelUpgraderResult upgrade(RexsModel rexsModel, boolean strictMode) throws RexsUpgradeException {
				ModelUpgraderV20toV21 upgrader = new ModelUpgraderV20toV21(rexsModel, strictMode);
				return upgrader.doupgrade();
			}
		});
	}

	/**
	 * @return
	 * 				The singleton instance of this class.
	 */
	public static synchronized UpgradeResolver getInstance() {
		if (instance == null)
			instance = new UpgradeResolver();
		return instance;
	}

	/**
	 * Registers a new {@link ModelUpgrader}.
	 *
	 * @param fromVersion
	 * 				The from REXS {@link RexsVersion}.
	 * @param toVersion
	 * 				The to REXS {@link RexsVersion}.
	 * @param upgrader
	 * 				Optional {@link ModelUpgrader}.
	 */
	public void register(RexsVersion fromVersion, RexsVersion toVersion, ModelUpgrader upgrader) {
		Map<RexsVersion, ModelUpgrader> toVersionRegisteredUpgraders = registeredUpgraders.computeIfAbsent(toVersion, k -> new HashMap<>());
		toVersionRegisteredUpgraders.put(fromVersion, upgrader);
	}

	/**
	 * Determines the {@link ModelUpgrader}s for a source version up to the target version.
	 * <p>
	 * The {@link ModelUpgrader}s are supplied in a {@link List}. The {@link ModelUpgrader}s must be executed in the order listed.
	 * If no upgraders are found, the list is empty.
	 *
	 * @param fromVersion
	 * 				The from REXS {@link RexsVersion}.
	 * @param toVersion
	 * 				The to REXS {@link RexsVersion}.
	 *
	 * @return
	 * 				A {@link List} of {@link ModelUpgrader}s.
	 *
	 */
	public List<ModelUpgrader> resolve(RexsVersion fromVersion, RexsVersion toVersion) {
		if (fromVersion == null || toVersion == null)
			return Collections.emptyList();

		Map<RexsVersion, ModelUpgrader> toVersionRegisteredUpgraders = registeredUpgraders.get(toVersion);
		if (toVersionRegisteredUpgraders == null)
			return Collections.emptyList();

		for (Entry<RexsVersion, ModelUpgrader> toVersionRegisteredUpgradersEntry : toVersionRegisteredUpgraders.entrySet()) {
			RexsVersion possibleFromVersion = toVersionRegisteredUpgradersEntry.getKey();
			if (fromVersion.equals(possibleFromVersion))
				return Stream.of(toVersionRegisteredUpgradersEntry.getValue()).collect(Collectors.toList());

			List<ModelUpgrader> upgraders = resolve(fromVersion, possibleFromVersion);
			if (!upgraders.isEmpty()) {
				upgraders.add(toVersionRegisteredUpgradersEntry.getValue());
				return upgraders;
			}
		}

		return Collections.emptyList();
	}
}
