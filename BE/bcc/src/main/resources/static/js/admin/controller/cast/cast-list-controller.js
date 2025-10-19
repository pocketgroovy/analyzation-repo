(function(){
	'use strict';

		var app = angular.module('BijinApp');
		app.controller('CastListController', ['errorHandler', 'modelResource', '$scope', '$modal', '$q', 'prefectureValue', '$window', 'updateInstagramResource', 'updateCastRankResource', 'bootstrapModal', 'countryValue', 'userMemoResource',
		function (errorHandler, modelResource, $scope, $modal, $q, prefectureValue, $window, updateInstagramResource, updateCastRankResource, bootstrapModal, countryValue, userMemoResource) {
				var ctrl = this;
				ctrl.userStatusOfDisplayedData = 1;
				ctrl.countryValue = countryValue;

				ctrl.search = {
					column : null,
					value : null
				}

				ctrl.sort = {
					column : null,
					value : null
				}
				
				ctrl.searchGender = {
						0 : "全て",
						1 : "男性",
						2 : "女性",
						3 : "その他"
				}

				ctrl.userStatusList = {
					1 : "本登録",
					0 : "仮登録",
				}
				

	            //helpモーダルを生成
	            ctrl.openHelpModal = function(){
	                bootstrapModal.help('<div style="padding: 10px;">1.以下のディレクトリ階層でzipファイルを生成する。<br/>' +
	                		'model/登録するcastごとに画像をまとめたディレクトリ/登録に使用する画像<br/>' +
	                		'※「登録するcastごとに画像をまとめたディレクトリ」のディレクトリ名はキャストごとにユニークな名前にしてください。<br/>' +
	                		'※「登録するcastごとに画像をまとめたディレクトリ」のディレクトリ名はexcelファイルの項目にある画像ディレクトリ名に記載してください。<br/><br/>' +
	                		'2.以下の手順でアップロード用のcsvファイルを作成する。<br/>' +
	                		'・登録情報をテンプレートのexcelファイルに記述する。<br/>' +
	                		'・メニューから「名前を付けて保存」を選択する。<br/>' +
	                		'・ファイル形式で「CSV(コンマ区切り)(.csv)」を選択し、保存する。<br/>' +
	                		'※「CSV UTF-8(コンマ区切り)(.csv)」ではなく「CSV(コンマ区切り)(.csv)」を選択してください。<br/><br/>' +
	                		'3.手順1、2で作成したzipファイルとcsvファイルを選択し、アップロードする。</div>',null,"キャスト一括登録手順",0,0).result.then(function () {
	                });
	            }
				

	            function getExtension(fileName) {
	                var ret;
	                if (!fileName) {
	                  return ret;
	                }
	                var fileTypes = fileName.split(".");
	                var len = fileTypes.length;
	                if (len === 0) {
	                  return ret;
	                }
	                ret = fileTypes[len - 1];
	                return ret;
	            }
				
	            ctrl.zipFileType = false;
	            $scope.$watch('ctrl.zip', function(data) {
	                ctrl.zipFileType = false;
	                if(data != null){
	                    ctrl.zipName = data.name;
	                    if(getExtension(data.name).toLowerCase() === "zip"){
	                    
	                    }else{
	                        ctrl.zipFileType = true;
	                    }
	                }
	            });
				
	            $scope.$watch('ctrl.selectUserStatus', function(data) {
	                if(data != null){
						ctrl.page.number = 1;
						ctrl.load();
						ctrl.userStatusOfDisplayedData = data;
	                }
				});
				
	            ctrl.csvFileType = false;
	            ctrl.csvValidateResult = 0;
	            $scope.$watch('ctrl.registerCsv', function(data) {
	                ctrl.csvFileType = false;
	                ctrl.csvValidateResult = 0;
	                if(data != null){
	                    ctrl.csvName = data.name;
	                    if(getExtension(data.name).toLowerCase() === "csv"){
	                        updateInstagramResource.registerValidate(ctrl.registerCsv, function(data) {
	                            ctrl.csvValidateResult = data.result;
	                        }, function (err) {
	                            errorHandler.handle(err);
	                        });
	                    }else{
	                        ctrl.csvFileType = true;
	                    }
	                }
	            });

				ctrl.fileType = false;
				ctrl.validateResult = 0;
				$scope.$watch('ctrl.registerCsvCastRank', function(data) {
					ctrl.fileType = false;
					ctrl.validateResult = 0;
					if(data != null){
						ctrl.csvCastRankName = data.name;
						if(getExtension(data.name).toLowerCase() === "csv"){
							updateCastRankResource.validate(ctrl.registerCsvCastRank, function(data) {
								ctrl.validateResult = data.result;
							}, function (err) {
								errorHandler.handle(err);
							});
						}else{
							ctrl.fileType = true;
						}
					}
				});

				ctrl.uploadCsvCastRank = function(){
					updateCastRankResource.uploadCsv(ctrl.registerCsvCastRank, function(data) {
						bootstrapModal.alert('キャストが一括登録されました').result.then(function () {
							ctrl.registerCsvCastRank = null;
							ctrl.fileType = false;
							ctrl.validateResult = 0;
							ctrl.csvCastRankName =  null;
							angular.element(document.getElementById('registerCsvCastRank')).val(null);
							$window.location.reload();
						});
					}, function (err) {
						errorHandler.handle(err);
					});
				}

				// 都道府県 objectを取得・格納
				ctrl.prefectureValue = prefectureValue;

				ctrl.init = function (page, genreTags){
					ctrl.page = page;
					ctrl.genreTags = _.object(_.map(genreTags, function(tag){ return [tag.id, tag.name]}));
					ctrl.genreTags[0] = "--";
				}
				
				// ページ変換
				// ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
				ctrl.load = function () {
					if(ctrl.searchParam.minHeight == null || ctrl.searchParam.minHeight == ""){
						ctrl.searchParam.minHeight = 0;
					}
					if(ctrl.searchParam.maxHeight == null || ctrl.searchParam.maxHeight == ""){
						ctrl.searchParam.maxHeight = 0;
					}
					
					modelResource.getPage({
						number: ctrl.page.number - 1,
						size: ctrl.page.size,
						minHeight: ctrl.searchParam.minHeight,
						maxHeight: ctrl.searchParam.maxHeight,
						searchProfileCode: ctrl.check.profileCodeSelected,
						searchAddress: ctrl.check.addressSelected,
						searchNickName: ctrl.check.nicknameSelected,
						searchLastName: ctrl.check.lastNameSelected,
						searchFirstName: ctrl.check.firstNameSelected,
						searchAffiliation: ctrl.check.affiliationSelected,
						searchSnsUsername: ctrl.check.snsUsername,
						searchTel: ctrl.check.telSelected,
						searchValue: ctrl.search.value,
						sortColumn: ctrl.sort.column,
						order: ctrl.sort.value,
						genderValue: ctrl.genderSearchValue,
						userStatus: ctrl.selectUserStatus
					}, function (data) {
						ctrl.page = data;
						console.log(data);
						ctrl.page.number++;
						if(ctrl.searchParam.minHeight == 0){
							ctrl.searchParam.minHeight = null;
						}
						if(ctrl.searchParam.maxHeight == 0){
							ctrl.searchParam.maxHeight = null;
						}
					}, function (err) {
						errorHandler.handle(err);
					});
				}

				// モデル(キャスト)削除
				ctrl.deleteModel = function(userId,userName) {
                    bootstrapModal.confirm('「' + userName + '」モデルを削除しますか？', '確認').result.then(function() {
						modelResource.deleteModel({id: userId},function (data) {
							bootstrapModal.alert('「' + userName + '」モデルを削除しました。').result.then();
							ctrl.load();
						  }, function (err) {
							errorHandler.handle(err);
							console.log(err);
						});
                    }, function(err) {
                        //errorHandler.handle(err);
                    });
				}

				// 検索時設定
				ctrl.search = function () {
					ctrl.page.number = 1;
					ctrl.load();
				}
				
				// 検索時設定
				ctrl.sort = function (sortColumn,sortValue) {
					ctrl.sort.value = sortValue;
					ctrl.sort.column = sortColumn;
					ctrl.page.number = 1;
					ctrl.load();
				}

				// 年齢・身長の検索設定
				ctrl.searchAgeHeightPref = function () {

					ctrl.page.number = 1;

					if(ctrl.searchParam.minHeight == null || ctrl.searchParam.minHeight == ""){
						ctrl.searchParam.minHeight = 0;
					}
					if(ctrl.searchParam.maxHeight == null || ctrl.searchParam.maxHeight == ""){
						ctrl.searchParam.maxHeight = 0;
					}

					modelResource.getPage({
						number: ctrl.page.number - 1,
						size: ctrl.page.size,
						minHeight: ctrl.searchParam.minHeight,
						maxHeight: ctrl.searchParam.maxHeight,
						pref: ctrl.searchParam.pref,
						genreTagId: ctrl.searchParam.genreTagId,
						profileCode: ctrl.searchParam.profileCode,
						userStatus: ctrl.selectUserStatus
					},
						function(data){
							ctrl.page = data;
							ctrl.page.number++;
							if(ctrl.searchParam.minHeight == 0){
								ctrl.searchParam.minHeight = null;
							}
							if(ctrl.searchParam.maxHeight == 0){
								ctrl.searchParam.maxHeight = null;
							}
						},
						function(err){
							ctrl.searchParam.minHeight = null;
							ctrl.searchParam.maxHeight = null;
							ctrl.searchParam.pref = 0;
							errorHandler.handle(err);
						}
					);
				}

				// クリア時設定
				ctrl.clear = function () {
					ctrl.search.column = null;
					ctrl.search.value = null;
					ctrl.sort.column = null;
					ctrl.sort.value = null;
					ctrl.page.number = 1;
					ctrl.load();
				}

				// タレントプロフィール画面
				ctrl.ModelProfModal = function (model) {
					$modal.open({
						templateUrl: 'model_prof_modal',
						controller: 'ModelProfController as ctrl',
						size: 'lg',
						resolve: {
							model : function () {
								return angular.copy(model);
							}
						}
					});
				}
				
		         // キャスト詳細画面
	            ctrl.openDetailModal = function (cast, adminRole) {
					userMemoResource.get({userId: cast.userId},
						function (data) {
							$modal.open({
								templateUrl: 'cast_detail_modal',
								controller: 'CastDetailController as ctrl',
								size: 'lg',
								resolve: {
									cast : function () {
										return {
											cast: angular.copy(cast),
											adminRole: adminRole
										}
									},
									userMemo: function () {
										return {
											info: angular.copy(data.userMemo)
										}
									}
								}
							}).result.then(
								function() {
									ctrl.load();
								}
							);
						})
	            };
	            
				ctrl.pageChange = function(path,profileCode){

		            var domain = window.location.hostname;
		            if(domain == "localhost")domain += ":8080";
		            ctrl.castBijinProfile = window.location.protocol + "//" + domain + path + profileCode;
					$window.open(ctrl.castBijinProfile,"_blank");
				};
				

	            ctrl.uploadZip = function(){
	                updateInstagramResource.uploadZip({zip:ctrl.zip,csv:ctrl.registerCsv}, function(data) {
	                    bootstrapModal.alert('キャストが一括登録されました').result.then(function () {
	                        ctrl.resetUploadInput();
	                        $window.location.reload();
	                    });
	                }, function (err) {
	                	var message = '一括登録でエラーが発生しました';
	                	if (err.data && 409 == err.data.status){
	                		message = err.data.message;
	                	}
	                	bootstrapModal.alert(message).result.then(function () {
	                		ctrl.resetUploadInput();
	                    });
//	                    errorHandler.handle(err);
	                });
	            };

	            ctrl.resetUploadInput = function() {
	                ctrl.zip = null;
	                ctrl.registerCsv = null;
	                ctrl.csvFileType = false;
	                ctrl.zipFileType = false;
	                ctrl.csvValidateResult = 0;
	                ctrl.csvName =  null;
	                ctrl.zipName = null;
	                angular.element(document.getElementById('registerCsv')).val(null);
	                angular.element(document.getElementById('registerZip')).val(null);
	            }

                ctrl.outputCsv = function() {
                    modelResource.outputCsv(function (data) {
                      bootstrapModal.alert('CSV出力処理を受け付けました。').result.then();
                    }, function (err) {
                      errorHandler.handle(err);
                      console.log(err);
                    });
                };
			}
		]);
})();
