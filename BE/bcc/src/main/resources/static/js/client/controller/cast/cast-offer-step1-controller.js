(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('CastOfferController',
		['$scope', 'offerResource', 'errorHandler', '$timeout', 'bootstrapModal', '$window', '$rootScope', '$modal', 'jobTemplateResource','$sce', 'inputValidator', 'urlSmallService',
		function($scope, offerResource, errorHandler, $timeout, bootstrapModal, $window, $rootScope, $modal, jobTemplateResource, $sce, inputValidator, urlSmallService) {
			var ctrl = this;
			
			ctrl.toggleTooltip = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				parent.children[2].style.display = "block";
			};

			ctrl.closeTooltip = function ($event) {
				var e = $event.currentTarget;
				var grandparent = e.parentElement.parentElement;
				grandparent.children[2].style.display = "none";
			}

			ctrl.copyText = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				e.children[0].style.display = "block";
				var copyText = parent.children[0].textContent;
				navigator.clipboard.writeText(copyText);
			}

			ctrl.mouseLeave = function ($event) {
				var e = $event.currentTarget;
				e.children[0].style.display = "none";
			}

			ctrl.handleLinkHover = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				parent.children[1].classList.add("underline");
			}

			ctrl.handleLinkLeave = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				parent.children[1].classList.remove("underline");
			}

			var currentItem = null
			window.dragStart = (event, element) => {
				currentItem = element
			}

			window.dragEnter = (event, element) => {
				event.preventDefault()
				const listItem = document.querySelector('.list-image-drag')

				if(element !== currentItem) {
					const index1 = Array.prototype.indexOf.call(listItem.children, element)
					const index2 = Array.prototype.indexOf.call(listItem.children, currentItem)
					console.log({index1, index2});
					if(index1 < index2){
						listItem.insertBefore(currentItem, element)
					}else {
						listItem.insertBefore(element, currentItem)
					}
					const idCurrent =  currentItem?.id
					const idElement =  element?.id
					currentItem?.setAttribute('id', idElement)
					element?.setAttribute('id', idCurrent)
					let imgTemp = ctrl.imgArray[index1];
					ctrl.imgArray[index1] = ctrl.imgArray[index2];
					ctrl.imgArray[index2] = imgTemp;

					let captionTemp = ctrl.captionArray[index1];
					ctrl.captionArray[index1] = ctrl.captionArray[index2];
					ctrl.captionArray[index2] = captionTemp;

				}
			};

			const IMAGE_PATH = "uploaded/job/";
			ctrl.imgArray = [];
			ctrl.captionArray = [];

			ctrl.init = function(client, job, models, created,listOfferType) {
				ctrl.client = client;
				ctrl.accountCreated = created;
				ctrl.jobDetailsInvalidFlag = false;
				// hblab add 31/03/2021
				ctrl.listOfferType = listOfferType;
				if (job) {
					ctrl.job = job;
					ctrl.job.offerType = ctrl.job.offerType.toString();
					ctrl.models = urlSmallService.changeListUrlImageToIcon(models);

					ctrl.modelIds = job.castIds;

					if (ctrl.job.mainImg && ctrl.job.mainImg !== 'delete') {
						var linkImg = {
							link: IMAGE_PATH + ctrl.job.jobToken + "/" + ctrl.job.mainImg
						}
						ctrl.imgArray.push(linkImg);
					}
					if (ctrl.job.img1) {
						var linkImg = {
							link: IMAGE_PATH + ctrl.job.jobToken + "/" + ctrl.job.img1
						}
						ctrl.imgArray.push(linkImg);
					}
					if (ctrl.job.img2) {
						var linkImg = {
							link: IMAGE_PATH + ctrl.job.jobToken + "/" + ctrl.job.img2
						}
						ctrl.imgArray.push(linkImg);
					}
					if (ctrl.job.img3) {
						var linkImg = {
							link: IMAGE_PATH + ctrl.job.jobToken + "/" + ctrl.job.img3
						}
						ctrl.imgArray.push(linkImg);
					}
					(async function () {
						for (let i = 0; i < ctrl.imgArray.length; i++) {

							if (ctrl.imgArray[i]?.linkWithoutLocationOrigin) {
								ctrl.pathImg = document.location.origin + '/' + ctrl.imgArray[i]?.linkWithoutLocationOrigin;
							} else {
								ctrl.pathImg = ctrl.imgArray[i]?.link;
							}
							const response = await fetch(ctrl.pathImg);
							const blob = await response.blob();
							ctrl.fileName = ctrl.imgArray[i]?.name ? ctrl.imgArray[i]?.name : ctrl.imgArray[i]?.link.substring(ctrl.imgArray[i]?.link.lastIndexOf('/') + 1);
							ctrl.file = new File([blob], ctrl.fileName, {type: blob.type});
							Object.defineProperty(ctrl.file, 'link', {
								value: ctrl.imgArray[i]?.link,
								writable: false
							});
							ctrl.imgArray[i] = ctrl.file;
						}
					})();
					ctrl.captionArray.push(ctrl.job.catchCopy);
					ctrl.captionArray.push(ctrl.job.img1Caption);
					ctrl.captionArray.push(ctrl.job.img2Caption);
					ctrl.captionArray.push(ctrl.job.img3Caption);
				} else {
					ctrl.job = {
		                    jobName: '',
		                    main: '',
		                    offerType: (ctrl.listOfferType != null && ctrl.listOfferType.length > 0) ? "" : null,
		                    newFlag: true
		                }
					ctrl.models = urlSmallService.changeListUrlImageToIcon(models);
					ctrl.modelIds = [];
					for (var i = 0; i < ctrl.models.length; i++) {
						ctrl.modelIds.push(ctrl.models[i].userId);
					}
				}
				if(ctrl.job.jobDetails==null){
					ctrl.job.jobDetails= '───────────────\n'
					+ '▼オファー概要\n'
					+ '───────────────\n'
					+ '\n'
					+ '＊オファーに関する詳細や参加キャストへのPRをご自由に入力ください＊\n'
					+ '\n'
					+ '例）地上波でのCM放送を予定しています\n'
					+ '例）イベントや屋外広告での広告を予定しています\n'
					+ '例）◯円相当のサービスを無料で体験いただけます\n'
					+ '	例）招待者限定のイベントに参加いただけます\n'
					+ '\n'
					+ '例）〇〇な方\n'
					+ '例）〇〇の実績がある方\n'
					+ '例）〇〇の資格を持っている方\n'
					+ '\n'
					+ '───────────────\n'
					+ '▼出演内容\n'
					+ '───────────────\n'
					+ '\n'
					+ '＊出演の流れやスケジュールなどご自由に入力ください＊\n'
					+ '\n'
					+ '───────────────\n'
					+ '▼参加条件と注意事項\n'
					+ '───────────────\n'
					+ '\n'
					+ '例） 撮影案件\n'
					+ '\n'
					+ '・お子様連れでご参加いただくことは出来ません\n'
					+ '・妊婦の方はご参加いただくとが出来ません\n'
					+ '・撮影に影響するほどの目立つピアス、タトゥー、歯列矯正などがある方はご参加いただけません\n'
					+ '・髪色、髪型、体型など、プロフィール・応募写真と実際の容姿に差違がある方はご参加いただけません\n'
					+ '\n'
					+ '例）SNS投稿案件\n'
					+ '\n'
					+ '・投稿したら期日までに必ず投稿URLをメッセージでお送りください\n'
					+ '・SNSに投稿した記事は投稿日から1年間は消さずに残してください\n'
					+ '・Instagramの投稿はフィード投稿が必須です（ストーリーズのみNG）\n'
					+ '・Instagramの投稿はフィード投稿とストーリーズ投稿です\n'
					+ '・投稿内容に不備がある場合は修正、または再投稿を依頼する場合がございます\n'
					+ '・無関係なテキスト、ハッシュタグなどがあった場合は修正または再投稿を依頼することがございます\n'
					+ '・投稿写真を複数アップする場合「1枚目」は商品写真に設定してください（無関係の写真NG）\n'
					+ '・投稿写真に自身の顔出しがNGの場合はご参加いただけません\n'
					+ '・期日までに指定の投稿回数がお約束できない場合はご参加いただけません' ;									
				}
				ctrl.checkJobDetailsChanged();
				ctrl.convertOfferTypeDescriptionToHTML();
				
			}

			/**
			 * jobdetailsが規定値かチェック
			 */
			ctrl.checkJobDetailsChanged = function(){
				var defaultText = '───────────────\n'
				+ '▼オファー概要\n'
				+ '───────────────\n'
				+ '\n'
				+ '＊オファーに関する詳細や参加キャストへのPRをご自由に入力ください＊\n'
				+ '\n'
				+ '例）地上波でのCM放送を予定しています\n'
				+ '例）イベントや屋外広告での広告を予定しています\n'
				+ '例）◯円相当のサービスを無料で体験いただけます\n'
				+ '	例）招待者限定のイベントに参加いただけます\n'
				+ '\n'
				+ '例）〇〇な方\n'
				+ '例）〇〇の実績がある方\n'
				+ '例）〇〇の資格を持っている方\n'
				+ '\n'
				+ '───────────────\n'
				+ '▼出演内容\n'
				+ '───────────────\n'
				+ '\n'
				+ '＊出演の流れやスケジュールなどご自由に入力ください＊\n'
				+ '\n'
				+ '───────────────\n'
				+ '▼参加条件と注意事項\n'
				+ '───────────────\n'
				+ '\n'
				+ '例） 撮影案件\n'
				+ '\n'
				+ '・お子様連れでご参加いただくことは出来ません\n'
				+ '・妊婦の方はご参加いただくとが出来ません\n'
				+ '・撮影に影響するほどの目立つピアス、タトゥー、歯列矯正などがある方はご参加いただけません\n'
				+ '・髪色、髪型、体型など、プロフィール・応募写真と実際の容姿に差違がある方はご参加いただけません\n'
				+ '\n'
				+ '例）SNS投稿案件\n'
				+ '\n'
				+ '・投稿したら期日までに必ず投稿URLをメッセージでお送りください\n'
				+ '・SNSに投稿した記事は投稿日から1年間は消さずに残してください\n'
				+ '・Instagramの投稿はフィード投稿が必須です（ストーリーズのみNG）\n'
				+ '・Instagramの投稿はフィード投稿とストーリーズ投稿です\n'
				+ '・投稿内容に不備がある場合は修正、または再投稿を依頼する場合がございます\n'
				+ '・無関係なテキスト、ハッシュタグなどがあった場合は修正または再投稿を依頼することがございます\n'
				+ '・投稿写真を複数アップする場合「1枚目」は商品写真に設定してください（無関係の写真NG）\n'
				+ '・投稿写真に自身の顔出しがNGの場合はご参加いただけません\n'
				+ '・期日までに指定の投稿回数がお約束できない場合はご参加いただけません'
	
				if(ctrl.job.jobDetails == defaultText){
					ctrl.jobDetailsInvalidFlag = true;
				}else{
					ctrl.jobDetailsInvalidFlag = false;
				}

				var inputValue = ctrl.job.jobDetails;
				ctrl.jobDetailsError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			}

            /**
			 * オファータイプのセット
			 */
			ctrl.selectOfferType = function(id) {
				ctrl.job.offerType = id;
			}

			ctrl.initCanSubmit = function() {
				// 状態を引き継ぐ場合には、ここに引き継ぐ
				ctrl.canSubmit = checkSubmitting();
			}

			/**
			 * 次のステップへいけるかの実際の判断を行うメソッド
			 * step1では案件名・対象名・案件のタイプが必須となる
			 */
			var checkSubmitting = function() {
				var canSubmit = true;
				if (ctrl.job.jobName == null || ctrl.job.jobName.trim() == '') {
					canSubmit = false;
				}
				if (ctrl.job.main == null || ctrl.job.main.trim() == '' || ctrl.job.offerType == null) {
					canSubmit = false;
				}
				return canSubmit;
			}

			/**
			 * 値監視
			 */
			$scope.$watchGroup(['ctrl.job.title', 'ctrl.job.main', 'ctrl.job.offerType', 'ctrl.job.jobName'], function() {
				ctrl.canSubmit = checkSubmitting();
			})

		    ctrl.yahoo_snippet_vars = function() {
		        var w = window;
		        w.yahoo_conversion_id = 1000400808;
		        w.yahoo_conversion_label = "yuUXCJfW3HMQkfjHkQM";
		        w.yahoo_conversion_value = 0;
		        w.yahoo_remarketing_only = false;
		    }

		    ctrl.yahoo_report_conversion = function() {
		    	ctrl.yahoo_snippet_vars();
		        window.yahoo_conversion_format = "3";
		        window.yahoo_is_call = true;
		        var opt = new Object();
		        var conv_handler = window['yahoo_trackConversion'];
		        console.log(typeof(conv_handler));
		        if (typeof(conv_handler) == 'function') {
		        	console.log(typeof(conv_handler));
		            conv_handler(opt);
		        }
		    }

			//下書き保存
			ctrl.draftSave = function(){
				offerResource.draft({offer: ctrl.job}, function (data) {
					bootstrapModal.alert('オファーが下書き保存されました。').result.then(function () {
						$window.location.pathname = '/client/job/';
					});
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
			}

			/**
             * 下書き保存したあとactionによる遷移
             */
			ctrl.draftAnd = function(action) {
				if (ctrl.imgArray.length !== 0) {
					ctrl.job.mainImg = ctrl.imgArray[0] ? ctrl.imgArray[0] : null;
					ctrl.job.img1 = ctrl.imgArray[1] ? ctrl.imgArray[1] : null;
					ctrl.job.img2 = ctrl.imgArray[2] ? ctrl.imgArray[2] : null;
					ctrl.job.img3 = ctrl.imgArray[3] ? ctrl.imgArray[3] : null;
				}
				if (ctrl.captionArray.length !== 0) {
					ctrl.job.catchCopy = ctrl.captionArray[0] ? ctrl.captionArray[0] : "";
					ctrl.job.img1Caption = ctrl.captionArray[1] ? ctrl.captionArray[1] : "";
					ctrl.job.img2Caption = ctrl.captionArray[2] ? ctrl.captionArray[2] : "";
					ctrl.job.img3Caption = ctrl.captionArray[3] ? ctrl.captionArray[3] : "";
				}
				// 設定（サーバー処理用）
                ctrl.job.castIds = ctrl.modelIds;
				// client設定
				ctrl.job.clientName = ctrl.client.name;
				ctrl.job.clientUrl = ctrl.client.url;

				// 「編集」の場合はjobIdを指定する
				var jobId = ctrl.job.id;
				offerResource.draftDesignationOffer({offer: ctrl.job}, function (data) {
					if (!jobId) {
						$rootScope.$emit("onConversionPage");
					}

					var dest = '';
					var message = 'オファーが下書き保存されました。';
					if (action == 'go' && ctrl.job.offerType != null) {
						dest = '/client/cast-offer/2/' + data.jobToken;
					} else {
						dest = '/client/job?tab=0';
					}
					bootstrapModal.alert(message).result.then(function () {
						$window.location.href = dest;
					});
				}, function (err) {
					errorHandler.handle(err);
				});
			}

			ctrl.removeImg = function () {
				ctrl.elementPositionRemove = event.currentTarget.parentElement.parentElement.getAttribute('id');

				var img = document.getElementById(ctrl.elementPositionRemove);

				if (img) {
					img.remove();
				}

				ctrl.imgArray.splice(parseInt(ctrl.elementPositionRemove.slice(-1)), 1);
				ctrl.captionArray.splice(parseInt(ctrl.elementPositionRemove.slice(-1)), 1);

				for (let i = 0; i < ctrl.imgArray.length; i++) {
					(async function () {

						ctrl.pathImg = document.location.origin + "/" + ctrl.imgArray[i].link;

						let response = await fetch(ctrl.pathImg);
						let data = await response.blob();
						let filename = response.url.substring(response.url.lastIndexOf('/') + 1);

						ctrl.file = new File([data], filename, {
							type: "image/jpeg",
						});
						Object.defineProperty(ctrl.file, 'link', {
							value: ctrl.imgArray[i].link,
							writable: false
						});
						ctrl.imgArray[i] = ctrl.file;
					})();
				}
			};

			ctrl.openSampleImageModal = function() {
				$modal.open({
					templateUrl: 'sample_image_modal',
					controller: 'SampleImageController as ctrl',
					size: 'md',
					resolve: {
						client : function () {
							return {
								client : angular.copy(ctrl.client),
								accountCreated : ctrl.accountCreated,
								kind: 0
							}
						},
						modelIds : function () { return null; }
					}
				}).result.then(function(data){
					if (!data.check) {
						if (ctrl.imgArray.length < 4) {
							ctrl.imgArray.push(data.image);
						} else {
							alert('ファイル登録可能数は4 枚です');
						}
					}
				});
			}

			ctrl.openCaptionImageModal = function(img) {
				ctrl.captionPosition = parseInt(event.currentTarget.parentElement.parentElement.getAttribute('id').slice(-1));
				$modal.open({
					templateUrl: 'caption_image_modal',
					controller: 'CaptionImageController as ctrl',
					size: 'sm',
					resolve: {
						image: function () {
							return img;
						},
						caption: function () {
							return ctrl.captionArray[ctrl.captionPosition];
						}
					}
				}).result.then(function(caption){
					if (caption !== undefined) {
						ctrl.captionArray[ctrl.captionPosition] = caption;
					}
				});
			}

            // 過去オファーコピー
            ctrl.copyPastOffer = function() {
                $modal.open({
                    templateUrl: 'past_offer_modal',
                    controller: 'PastOfferController as ctrl',
                    size: 'lg',
                    resolve: {
                        client : function () {
                            return {
                                client : angular.copy(ctrl.client),
                                accountCreated : ctrl.accountCreated,
                                kind: 1
                            }
                        },
                        modelIds : function() {
                            return angular.copy(ctrl.modelIds);
                        }
                    }
                }).result.then(function(){
                    ctrl.load();
                });
			}

			//open modal confirm redirect page
			ctrl.redirectLink = function(link) {
                var linkHref = $window.location.pathname;
                if(linkHref === ("/client/cast-offer") || linkHref.includes("/client/cast-offer/2/") || linkHref.includes("/client/cast-offer/1/")
                || linkHref.includes("/client/cast-offer/3/")) {
                    $modal.open({
                        templateUrl: 'redirect_confirm_modal',
                        controller: function ($scope, $modalInstance) {
                            $scope.ok = function () {
                                // キーワード検索フォームに値が入力されているか判定
                                $window.location.href = link;
                            };
    
                            $scope.close = function () {
                                $modalInstance.close();
                            };
                        },
                        size: 'md'
                    })
                } else {
                    $window.location.href = link;
                }
            }
			
			// テンプレート
			ctrl.openTemplate = function () {
				jobTemplateResource.getList(function (data) {
					$modal.open({
						templateUrl: 'template_modal',
						controller: 'JobTemplateController as ctrl',
						size: 'lg',
						resolve: {
							templates: function () {
								return data; 
							},
							modelIds: function () { 
								return angular.copy(ctrl.modelIds);
							},
							kind: function () { 
								return 1; 
							},
							listOfferType: function () {
								return ctrl.listOfferType;
							}
						}
					})
				}, function (err) {
					errorHandler.handle(err);
				});
			}

			// youtube_modal
			ctrl.youtubeModal = function () {
				$modal.open({
					templateUrl: 'youtube_modal',
					controller: function ($scope, $modalInstance) {
						$scope.ok = function () {
							$modalInstance.close();
						};

						$scope.close = function () {
							$modalInstance.dismiss();
						};
					},
					size: 'lg'
				})
			}

			// HBLAB 20210406 convert offerType to html
			ctrl.convertOfferTypeDescriptionToHTML = function (){
				ctrl.listOfferType.forEach(function(i){
					i.description = $sce.trustAsHtml( i.description.replaceAll('[ui]','<ul class="recruit-offer-genre__list">')
						.replaceAll('[/ui]','</ul>')
						.replaceAll('[li]','<li class="recruit-offer-genre__list__item">')
						.replaceAll('[/li]','</li>')
						.replaceAll('[p]','<p  class="recruit-offer-genre__text">')
						.replaceAll('[/p]','</p>'))
					;

				});
			}

			//選択中のキャスト表示位置調整
			var timer = false;
            $(window).on('resize', function() {
                if (timer != false) {
                    clearTimeout(timer);
                }
                timer = setTimeout(function() {
					var padding = 0;
					var container_w = $('.recruit-offer-castlist__list').width();
					var container_outer_w = $('.recruit-offer-castlist__list').outerWidth(true);
					var content_outer_w = $('.recruit-offer-castlist__list__item:eq(0)').outerWidth(true);
					if (container_outer_w < (content_outer_w * 5)) {
						padding = (container_w % content_outer_w) / 2;
					}
					$('.recruit-offer-castlist__list').css('padding-left', padding);
                }, 50);
            }).resize();

			ctrl.validateOfferName = function () {
				var inputValue = ctrl.job.jobName;
				ctrl.offerNameError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};

			ctrl.validateInputService = function () {
				var inputValue = ctrl.job.main;
				ctrl.inputServiceError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};

			ctrl.validateURL = function () {
				var inputValue = ctrl.job.url;
				ctrl.inputURLError = inputValidator.checkErrorUrlInputField(inputValue);
			};
			
			ctrl.adjustCastName = function (text) {
                if (text != null) {
                    if (text.length > 10) {
                        return text.substr(0, 10) + "...";
                    } else {
                        return text;
                    }
                } else {
                    return "";
                }
            }

			ctrl.goToTop = function () {
				document.body.scrollTop = 0;
				document.documentElement.scrollTop = 0;
			}
		}
	])
})();
